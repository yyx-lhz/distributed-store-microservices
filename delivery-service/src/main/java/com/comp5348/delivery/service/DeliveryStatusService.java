package com.comp5348.delivery.service;

import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

/**
 * start: initialize purchased
 * updateStatus(orderId, newStatus)
 * getStatus(orderId)
 */
@Service
public class DeliveryStatusService {

    public enum DeliveryStatus {
        RECEIVED,
        PICKED_UP, 
        IN_TRANSIT,
        DELIVERED,   
        FAILED
    }

    private final ConcurrentMap<Long, DeliveryStatus> orderStates = new ConcurrentHashMap<>();
    private final StatusNotice notifier;

    public DeliveryStatusService(StatusNotice notifier) {
        this.notifier = notifier;
    }

    /** Initialize the order state as Received and send notification */
    public void start(Long orderId) {
        DeliveryStatus initial = orderStates.putIfAbsent(orderId, DeliveryStatus.RECEIVED);
        DeliveryStatus curr = (initial == null) ? DeliveryStatus.RECEIVED : initial;

        // send the notification:
        if (initial == null){
            notifier.sendNotification(orderId, curr.name());
        }
        System.out.println("Delivery Starts! Your orderId: " + orderId+"Status:"+ curr);
    }

    /** Update the order status and send notification */
    public void updateStatus(Long orderId, String newStatus) {
        DeliveryStatus nextStatus;
        try {
            nextStatus = DeliveryStatus.valueOf(newStatus.toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Invalid input status: " + newStatus);
        }

        orderStates.put(orderId, nextStatus);
        System.out.println("Updated orderId = " + orderId + " -> " + nextStatus.name());
        notifier.sendNotification(orderId, nextStatus.name());
    }

    /** Get the current status of the order */
    public DeliveryStatus getStatus(Long orderId) {
        return orderStates.get(orderId);
    }

    /*timer */
    public List<Long> validOrders(){
        List<Long>validId = new ArrayList<>(); // to store the id
        for (Map.Entry<Long, DeliveryStatus> e: orderStates.entrySet()){
            DeliveryStatus s = e.getValue();
            if (s != DeliveryStatus.DELIVERED && s != DeliveryStatus.FAILED) {
                validId.add(e.getKey());}

        }
        return validId;
    }
}

