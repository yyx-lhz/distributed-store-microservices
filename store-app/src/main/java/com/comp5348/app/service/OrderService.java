package com.comp5348.app.service;

import com.comp5348.app.dto.*;
import com.comp5348.app.entity.Order;
import com.comp5348.app.entity.OrderItem;
import com.comp5348.app.entity.Product;
import com.comp5348.app.entity.User;
import com.comp5348.app.exception.OrderProcessingException;
import com.comp5348.app.exception.ResourceNotFoundException;
import com.comp5348.app.repository.OrderRepository;
import com.comp5348.app.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class OrderService {

    private final OrderRepository orderRepository;
    private final ProductRepository productRepository;
    private final WarehouseConnector warehouseConnector;
    private final BankConnector bankConnector;
    private final DeliveryConnector deliveryConnector;
    private final AuthService authService;
    private final NotificationManager notificationManager;

    @Transactional
    public OrderResponse placeOrder(String username, OrderRequest request) {
        log.info("Processing order for user: {}, product: {}, quantity: {}",
                username, request.getProductId(), request.getQuantity());

        User user = authService.getUserByUsername(username);

        // Get product to get the price
        Product product = productRepository.findByProductId(request.getProductId())
                .orElseThrow(() -> new ResourceNotFoundException("Product not found: " + request.getProductId()));

        // Create order entity
        Order order = new Order();
        order.setUserId(user.getId());
        order.setStatus(Order.OrderStatus.PENDING);
        order.setTotalPrice(product.getPrice().multiply(new BigDecimal(request.getQuantity())));

        // Save order to get ID
        order = orderRepository.save(order);
        log.info("Order created with ID: {}", order.getId());

        String orderId = String.valueOf(order.getId());

        try {
            // Step 1: Reserve stock from warehouse
            log.info("Step 1: Reserving stock for order: {}", orderId);
            StockReservationResponse stockResponse = warehouseConnector.reserveStock(
                    orderId,
                    request.getProductId(),
                    request.getQuantity()
            );

            if (stockResponse == null || !"reserved".equalsIgnoreCase(stockResponse.getStatus())) {
                throw new OrderProcessingException("Stock reservation failed: " +
                        (stockResponse != null ? stockResponse.getDetails() : "No response from warehouse"));
            }

            // Add order item
            OrderItem orderItem = new OrderItem();
            orderItem.setProductId(request.getProductId());
            orderItem.setQuantity(request.getQuantity());
            orderItem.setWarehouseId(stockResponse.getWarehouseId());
            orderItem.setUnitPrice(product.getPrice());
            order.addItem(orderItem);
            order = orderRepository.save(order);

            // Step 2: Process payment
            log.info("Step 2: Processing payment for order: {}", orderId);
            boolean paymentSuccess = bankConnector.processPayment(
                orderId,
                user.getBankAccount() != null ? user.getBankAccount() : "CUSTOMER_001",
                order.getTotalPrice()
            );
            
            if (!paymentSuccess) {
                log.error("Payment failed for order: {}", orderId);
                // 回滚库存
                warehouseConnector.rollbackReservation(orderId, "payment_failed");
                order.setStatus(Order.OrderStatus.FAILED);
                orderRepository.save(order);
                
                // Send failure notification
                notificationManager.sendOrderCancellation(
                    user.getEmail(), 
                    orderId, 
                    "Payment processing failed"
                );
                
                throw new OrderProcessingException("Payment failed");
            }
            
            order.setStatus(Order.OrderStatus.PAYMENT_COMPLETED);
            orderRepository.save(order);
            log.info("Payment completed for order: {}", orderId);

            order.setStatus(Order.OrderStatus.CONFIRMED);
            order = orderRepository.save(order);
            deliveryConnector.requestDelivery(orderId);

            // Step 4: Send confirmation email
            notificationManager.sendOrderConfirmation(
                    user.getEmail(),
                    orderId,
                    order.getTotalPrice().toString()
            );

            return mapToOrderResponse(order);

        } catch (OrderProcessingException e) {
            throw e;
        } catch (Exception e) {
            log.error("Unexpected error processing order: {}", orderId, e);
            order.setStatus(Order.OrderStatus.FAILED);
            orderRepository.save(order);
            throw new OrderProcessingException("Order processing failed: " + e.getMessage(), e);
        }
    }

    public OrderResponse getOrder(Long orderId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found: " + orderId));
        return mapToOrderResponse(order);
    }

    public List<OrderResponse> getUserOrders(String username) {
        User user = authService.getUserByUsername(username);
        List<Order> orders = orderRepository.findByUserIdOrderByCreatedAtDesc(user.getId());
        return orders.stream()
                .map(this::mapToOrderResponse)
                .collect(Collectors.toList());
    }

    @Transactional
    public void cancelOrder(Long orderId, String username) {
        log.info("Cancelling order: {} by user: {}", orderId, username);

        User user = authService.getUserByUsername(username);
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found: " + orderId));

        if (!order.getUserId().equals(user.getId())) {
            throw new IllegalArgumentException("Order does not belong to user");
        }

        if (order.getStatus() == Order.OrderStatus.DELIVERED ||
                order.getStatus() == Order.OrderStatus.CANCELLED) {
            throw new IllegalArgumentException("Order cannot be cancelled in current status: " + order.getStatus());
        }

        // Rollback stock
        warehouseConnector.rollbackReservation(String.valueOf(orderId), "order_cancelled");

        // Process refund if payment was made
        String refundStatus = "No payment to refund";
        if (order.getStatus() == Order.OrderStatus.CONFIRMED || 
            order.getStatus() == Order.OrderStatus.PAYMENT_COMPLETED) {
            
            log.info("Processing refund for order: {}", orderId);
            boolean refundSuccess = bankConnector.processRefund(
                String.valueOf(orderId),
                user.getBankAccount(),
                order.getTotalPrice()
            );
            
            refundStatus = refundSuccess ? 
                "Refund of $" + order.getTotalPrice() + " completed successfully" : 
                "Refund processing failed - please contact support";
            
            log.info("Refund status for order {}: {}", orderId, refundStatus);
        }

        order.setStatus(Order.OrderStatus.CANCELLED);
        orderRepository.save(order);

        // Send cancellation email with refund info
        notificationManager.sendOrderCancellation(
                user.getEmail(),
                String.valueOf(orderId),
                "Order cancelled by user. " + refundStatus
        );
        log.info("Order cancelled successfully: {}", orderId);
    }

    private OrderResponse mapToOrderResponse(Order order) {
        List<OrderItemResponse> items = order.getItems().stream()
                .map(item -> new OrderItemResponse(
                        item.getProductId(),
                        item.getQuantity(),
                        item.getWarehouseId(),
                        item.getUnitPrice()
                ))
                .collect(Collectors.toList());

        return new OrderResponse(
                order.getId(),
                order.getStatus().name(),
                order.getTotalPrice(),
                order.getCreatedAt(),
                items
        );
    }
}
