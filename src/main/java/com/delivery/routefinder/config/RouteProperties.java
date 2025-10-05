package com.delivery.routefinder.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

/**
 * Configuration properties for route optimization.
 * Values are loaded from application.yml.
 */
@Configuration
@ConfigurationProperties(prefix = "route.optimization")
@Data
public class RouteProperties {
    
    /**
     * Average delivery speed in kilometers per hour.
     * Default: 20 km/h (typical for city traffic with bikes/scooters)
     */
    private double averageSpeedKmh = 20.0;
    
    /**
     * Solver to use for route optimization.
     * Options: "greedy" (default), "smart-batch"
     */
    private String solver = "greedy";
}

