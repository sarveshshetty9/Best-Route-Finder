package com.delivery.routefinder.domain;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * Represents a delivery order connecting a restaurant to a consumer.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Order {
    
    private String orderId;
    private Restaurant restaurant;
    private Consumer consumer;
    private LocalDateTime orderPlacedTime;
    
    /**
     * Gets the order placement time or defaults to current time if not set.
     * 
     * @return the order placement time
     */
    public LocalDateTime getOrderPlacedTime() {
        return orderPlacedTime != null ? orderPlacedTime : LocalDateTime.now();
    }
}

