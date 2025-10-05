package com.delivery.routefinder.domain;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Represents a restaurant from which an order is placed.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Restaurant {
    
    private String id;
    private String name;
    private GeoLocation location;
    private double averagePreparationTimeMinutes;
    
    /**
     * Gets the preparation time in hours for calculations.
     * 
     * @return preparation time in hours
     */
    public double getPreparationTimeHours() {
        return averagePreparationTimeMinutes / 60.0;
    }
}

