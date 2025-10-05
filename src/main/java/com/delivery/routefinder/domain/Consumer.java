package com.delivery.routefinder.domain;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Represents a consumer (delivery destination).
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Consumer {
    
    private String id;
    private String name;
    private GeoLocation location;
}

