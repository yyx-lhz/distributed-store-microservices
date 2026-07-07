package com.comp5348.warehouse.messaging;

import com.comp5348.warehouse.config.RabbitMQConfig;
import com.comp5348.warehouse.dto.RollbackRequest;
import com.comp5348.warehouse.dto.StockReservationRequest;
import com.comp5348.warehouse.dto.StockReservationResponse;
import com.comp5348.warehouse.service.ReservationHandler;
import com.comp5348.warehouse.service.StockManager;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class RollbackHandler {

    private final ReservationHandler reservationHandler;
    private final StockManager stockManager;
    private final RabbitTemplate rabbitTemplate;

    @RabbitListener(queues = RabbitMQConfig.WAREHOUSE_RESERVE_QUEUE)
    public void handleReservationRequest(StockReservationRequest request) {
        log.info("Received reservation request for order: {}", request.getOrderId());

        String currentWarehouseId = stockManager.getCurrentWarehouseId();
        // If request warehouse id is null then set it with currentWarehouseId
        if (request.getWarehouseId() == null) {
            request.setWarehouseId(currentWarehouseId);
        }
        // Check if request is for this warehouse
        else if (!currentWarehouseId.equals(request.getWarehouseId())) {
            log.info("Ignoring request for different warehouse: {} (current: {})",
                    request.getWarehouseId(), currentWarehouseId);
            return;
        }

        // Process reservation
        StockReservationResponse response = reservationHandler.reserveItems(request);

        // Send response back
        sendResponse(response);
    }

    @RabbitListener(queues = RabbitMQConfig.WAREHOUSE_ROLLBACK_QUEUE)
    public void handleRollbackRequest(RollbackRequest request) {
        log.info("Received rollback request for order: {}, reason: {}",
                request.getOrderId(), request.getReason());

        String currentWarehouseId = stockManager.getCurrentWarehouseId();

        // Release reservation
        reservationHandler.releaseReservation(request.getOrderId(), currentWarehouseId);

        log.info("Rollback completed for order: {}", request.getOrderId());
    }

    private void sendResponse(StockReservationResponse response) {
        log.info("Sending reservation response for order: {}, status: {}",
                response.getOrderId(), response.getStatus());

        rabbitTemplate.convertAndSend(
                RabbitMQConfig.WAREHOUSE_EXCHANGE,
                RabbitMQConfig.WAREHOUSE_RESPONSE_KEY,
                response
        );
    }
}
