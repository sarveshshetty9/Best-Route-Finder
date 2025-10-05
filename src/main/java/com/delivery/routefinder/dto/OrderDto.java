package com.delivery.routefinder.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Order DTO.
 * Pure data transfer object - conversion logic moved to DomainMapper (SOLID: SRP).
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OrderDto {
    
    @NotBlank(message = "Order ID is required")
    private String id;
    
    @NotNull(message = "Restaurant is required")
    @Valid
    private RestaurantDto restaurant;
    
    @NotNull(message = "Consumer is required")
    @Valid
    private ConsumerDto consumer;
}

