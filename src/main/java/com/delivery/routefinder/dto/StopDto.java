package com.delivery.routefinder.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Represents a stop in the route (either restaurant pickup or consumer delivery).
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class StopDto {
    
    private Integer seq;
    private String type;  // "RESTAURANT" or "CONSUMER"
    private String orderId;
    private Double eta;  // Cumulative time in minutes
    private Double wait; // Wait time in minutes (only for RESTAURANT stops)
}

