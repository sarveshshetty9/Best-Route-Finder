package com.delivery.routefinder.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * Request for best route calculation.
 * Speed is configured at system level (not per request).
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Request for calculating the best delivery route")
public class BestRouteRequest {
    
    @NotNull(message = "Start location is required")
    @Valid
    @Schema(description = "Starting location (delivery executive's current position)", required = true)
    private LocationDto start;
    
    @NotEmpty(message = "At least one order is required")
    @Valid
    @Schema(description = "List of orders to deliver (minimum 1 order)", required = true)
    private List<OrderDto> orders;
    
    @Schema(
        description = "Routing strategy to use. Options: 'greedy' (simple, best for hot food) or 'smart-batch' (batching, best for efficiency). If not provided, uses configured default.",
        example = "greedy",
        allowableValues = {"greedy", "smart-batch"}
    )
    private String strategy;
    
    @Schema(hidden = true, description = "Average speed in km/h (set automatically by service from configuration)")
    private double averageSpeedKmh;
}

