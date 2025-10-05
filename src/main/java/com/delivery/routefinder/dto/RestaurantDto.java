package com.delivery.routefinder.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Restaurant DTO.
 * Pure data transfer object - conversion logic moved to DomainMapper (SOLID: SRP).
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RestaurantDto {
    
    @NotNull(message = "Restaurant latitude is required")
    @Min(value = -90)
    @Max(value = 90)
    private Double lat;
    
    @NotNull(message = "Restaurant longitude is required")
    @Min(value = -180)
    @Max(value = 180)
    private Double lon;
    
    @NotNull(message = "Preparation minutes is required")
    @Positive(message = "Preparation minutes must be positive")
    private Double prepMinutes;
}

