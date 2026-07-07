package com.comp5348.delivery.service;

import com.comp5348.delivery.service.DeliveryStatusService;
import com.comp5348.delivery.service.DeliveryStatusService.DeliveryStatus;
import com.comp5348.delivery.service.StatusNotice;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class Simulator {

    private final DeliveryStatusService statusService;
    private final StatusNotice notifier;

    /*
     * every 5 secs to scan and push
     */
    @Scheduled(fixedDelay = 5000, initialDelay = 5000)
    public void simulateStatus(){
        List<Long>isValidOrders = statusService.validOrders();
        if (isValidOrders.isEmpty()) return;

        for (Long orderId : isValidOrders){
            DeliveryStatus curr = statusService.getStatus(orderId);
            DeliveryStatus next = getNewStatus(curr);

            if (next == null) continue;

            /*simultes */
            if(ThreadLocalRandom.current().nextDouble() < 0.05 && 
            next != DeliveryStatus.DELIVERED) {
                next = DeliveryStatus.FAILED;
            }        

            statusService.updateStatus(orderId, next.name() );

            System.out.println("Order " + orderId + " : " + curr + " -> " + next);
        
        }    
    }
    /*change the staus */

    private DeliveryStatus getNewStatus (DeliveryStatus curr) {
        if (curr == null) return null;
        switch ( (curr)) {
            case RECEIVED: return DeliveryStatus.PICKED_UP;
            case PICKED_UP: return DeliveryStatus.IN_TRANSIT;
            case IN_TRANSIT: return DeliveryStatus.DELIVERED;
        
            default: return null;
        }
    }
    
}
