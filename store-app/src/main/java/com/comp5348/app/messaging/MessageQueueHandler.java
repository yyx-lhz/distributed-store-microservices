package com.comp5348.app.messaging;

import com.comp5348.app.config.RabbitMQConfig;
import com.comp5348.app.dto.StockReservationRequest;
import com.comp5348.app.dto.StockReservationResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

@Component
@RequiredArgsConstructor
@Slf4j
public class MessageQueueHandler {

    private final RabbitTemplate rabbitTemplate;
    private final Map<String, StockReservationResponse> responseMap = new ConcurrentHashMap<>();
    private final Map<String, CountDownLatch> latchMap = new ConcurrentHashMap<>();

    public void sendReservationRequest(StockReservationRequest request) {
        log.info("Sending stock reservation request for order: {}", request.getOrderId());
        rabbitTemplate.convertAndSend(
                RabbitMQConfig.WAREHOUSE_EXCHANGE,
                RabbitMQConfig.WAREHOUSE_RESERVE_KEY,
                request
        );
    }

    public void sendRollbackRequest(String orderId, String reason) {
        log.info("Sending rollback request for order: {}, reason: {}", orderId, reason);
        Map<String, Object> rollbackRequest = Map.of(
                "orderId", orderId,
                "reason", reason,
                "timestamp", LocalDateTime.now().toString()
        );
        rabbitTemplate.convertAndSend(
                RabbitMQConfig.WAREHOUSE_EXCHANGE,
                RabbitMQConfig.WAREHOUSE_ROLLBACK_KEY,
                rollbackRequest
        );
    }

    public void sendCommitRequest(String orderId, String warehouseId) {
        log.info("Sending commit request for order: {}, warehouse: {}", orderId, warehouseId);
        Map<String, Object> commitRequest = Map.of(
                "orderId", orderId,
                "warehouseId", warehouseId,
                "timestamp", LocalDateTime.now().toString()
        );
        rabbitTemplate.convertAndSend(
                RabbitMQConfig.WAREHOUSE_EXCHANGE,
                RabbitMQConfig.WAREHOUSE_COMMIT_KEY,
                commitRequest
        );
    }

    @RabbitListener(queues = RabbitMQConfig.WAREHOUSE_RESPONSE_QUEUE)
    public void handleWarehouseResponse(StockReservationResponse response) {
        log.info("Received warehouse response for order: {}, status: {}",
                response.getOrderId(), response.getStatus());

        responseMap.put(response.getOrderId(), response);

        CountDownLatch latch = latchMap.get(response.getOrderId());
        if (latch != null) {
            latch.countDown();
        }
    }

    public StockReservationResponse waitForResponse(String orderId, long timeoutSeconds) {
        CountDownLatch latch = new CountDownLatch(1);
        latchMap.put(orderId, latch);

        try {
            log.debug("Waiting for response for order: {} with timeout: {}s", orderId, timeoutSeconds);
            boolean received = latch.await(timeoutSeconds, TimeUnit.SECONDS);

            if (received) {
                StockReservationResponse response = responseMap.remove(orderId);
                log.debug("Response received for order: {} within timeout", orderId);
                return response;
            } else {
                log.warn("TIMEOUT: No warehouse response received for order: {} after {}s", orderId, timeoutSeconds);
                // Clean up the response map in case a late response arrives
                responseMap.remove(orderId);
                return null;
            }
        } catch (InterruptedException e) {
            log.error("Thread interrupted while waiting for warehouse response for order: {}", orderId, e);
            Thread.currentThread().interrupt();
            // Clean up on interruption
            responseMap.remove(orderId);
            return null;
        } finally {
            // Always clean up the latch
            latchMap.remove(orderId);
        }
    }
}
