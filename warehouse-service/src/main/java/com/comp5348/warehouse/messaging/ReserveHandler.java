package com.comp5348.warehouse.messaging;

import com.comp5348.warehouse.config.RabbitMQConfig;
import com.comp5348.warehouse.dto.CommitReservationRequest;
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
public class ReserveHandler {

    private final ReservationHandler reservationHandler;
    private final StockManager stockManager;
    private final RabbitTemplate rabbitTemplate;

    @RabbitListener(queues = RabbitMQConfig.WAREHOUSE_RESERVE_QUEUE, concurrency = "1")
    public void handleReservationRequest(StockReservationRequest request) {
        String currentWarehouseId = stockManager.getCurrentWarehouseId();
        log.info("[{}] Received reservation request for order: {}", currentWarehouseId, request.getOrderId());

        // If warehouseId is specified and it's not for us, ignore it
        if (request.getWarehouseId() != null && !currentWarehouseId.equals(request.getWarehouseId())) {
            log.debug("[{}] Ignoring request for different warehouse: {}",
                    currentWarehouseId, request.getWarehouseId());
            return;
        }

        // Competitive reservation: Check if we can fulfill it
        log.info("[{}] Attempting to reserve stock for order: {}", currentWarehouseId, request.getOrderId());

        // Set our warehouse ID in the request
        request.setWarehouseId(currentWarehouseId);

        // Try to process reservation
        StockReservationResponse response = reservationHandler.reserveItems(request);

        // Send response if we successfully reserved
        if ("reserved".equalsIgnoreCase(response.getStatus())) {
            log.info("[{}] Successfully reserved stock for order: {}, sending SUCCESS response",
                    currentWarehouseId, request.getOrderId());
            sendResponse(response);
        } else {
            log.info("[{}] Could not reserve stock for order: {} - {}",
                    currentWarehouseId, request.getOrderId(), response.getDetails());

            // Send failure response after a small delay to give other warehouses a chance
            // This ensures Store App doesn't wait full 10 seconds if all warehouses fail
            try {
                Thread.sleep(500); // Wait 500ms for other warehouses
                log.info("[{}] Sending FAILURE response for order: {}", currentWarehouseId, request.getOrderId());
                sendResponse(response);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                log.error("Interrupted while waiting to send failure response", e);
            }
        }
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

    @RabbitListener(queues = RabbitMQConfig.WAREHOUSE_COMMIT_QUEUE)
    public void handleCommitRequest(CommitReservationRequest request) {
        log.info("Received commit request for order: {}, warehouse: {}",
                request.getOrderId(), request.getWarehouseId());

        String currentWarehouseId = stockManager.getCurrentWarehouseId();

        // Check if this commit is for this warehouse
        if (request.getWarehouseId() != null && !currentWarehouseId.equals(request.getWarehouseId())) {
            log.debug("[{}] Ignoring commit request for different warehouse: {}",
                    currentWarehouseId, request.getWarehouseId());
            return;
        }

        // Commit reservation
        reservationHandler.commitReservation(request.getOrderId(), currentWarehouseId);

        log.info("Commit completed for order: {}", request.getOrderId());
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
