package com.comp5348.app.service;

import com.comp5348.app.entity.Order;
import com.comp5348.app.entity.User;
import com.comp5348.app.exception.ResourceNotFoundException;
import com.comp5348.app.repository.OrderRepository;
import com.comp5348.app.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Slf4j
public class DeliveryStatusHandler {

    private final OrderRepository orderRepository;
    private final UserRepository userRepository;
    private final NotificationManager notificationManager;

    @Transactional
    public void handleStatusUpdate(Long orderId, String status) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found: " + orderId));

        String normalizedStatus = status == null ? "" : status.trim().toUpperCase();
        if ("DELIVERED".equals(normalizedStatus)) {
            order.setStatus(Order.OrderStatus.DELIVERED);
        } else if ("FAILED".equals(normalizedStatus) || "DELIVERY_FAILED".equals(normalizedStatus)) {
            order.setStatus(Order.OrderStatus.DELIVERY_FAILED);
        }

        orderRepository.save(order);

        User user = userRepository.findById(order.getUserId()).orElse(null);
        if (user != null) {
            notificationManager.sendDeliveryUpdate(user.getEmail(), String.valueOf(orderId), normalizedStatus);
        }

        log.info("Handled delivery status update for order {}: {}", orderId, normalizedStatus);
    }
}
