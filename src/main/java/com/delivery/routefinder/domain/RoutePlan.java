package com.delivery.routefinder.domain;

import lombok.Value;

import java.util.List;

/**
 * Complete optimized route plan with all stops and total time.
 */
@Value
public class RoutePlan {
    /** Ordered list of stops in the route */
    List<Stop> stops;
    
    /** Total time for the entire route (minutes) */
    double totalMinutes;
}

