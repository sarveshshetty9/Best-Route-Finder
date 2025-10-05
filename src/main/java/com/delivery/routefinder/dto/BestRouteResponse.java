package com.delivery.routefinder.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * Simplified response for best route calculation.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BestRouteResponse {
    
    private Double totalMinutes;
    private List<StopDto> stops;
}

