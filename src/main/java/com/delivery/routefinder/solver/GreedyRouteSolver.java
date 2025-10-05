package com.delivery.routefinder.solver;

import com.delivery.routefinder.domain.*;
import com.delivery.routefinder.mapper.DomainMapper;
import com.delivery.routefinder.service.TravelTimeCalculator;
import org.springframework.stereotype.Service;

import java.util.*;

/**
 * Greedy algorithm for delivery route optimization.
 * 
 * Approach:
 * 1. Sort orders by "earliest ready time" (prep_time + travel_from_start)
 * 2. For each order: pickup → deliver immediately (no batching)
 * 3. Move to next order and repeat
 * 
 * Time Complexity: O(N log N) for sorting + O(N) for route building
 * Space Complexity: O(N)
 */
@Service
public class GreedyRouteSolver extends BaseRouteSolver {

    public GreedyRouteSolver(TravelTimeCalculator timeCalculator, DomainMapper domainMapper) {
        super(timeCalculator, domainMapper);
    }

    @Override
    protected List<Stop> buildRoute(List<Order> orders, GeoLocation start, double speedKmph) {
        // Sort orders by "earliest ready time"
        List<Order> sortedOrders = sortByEarliestReady(orders, start, speedKmph);
        
        // Build route by visiting each order in sequence
        return buildSequentialRoute(sortedOrders, start, speedKmph);
    }
    
    /**
     * Sort orders by "earliest ready time" = prep_time + travel_time_from_start.
     * This ensures we handle orders that will be ready earliest first.
     */
    private List<Order> sortByEarliestReady(List<Order> orders, GeoLocation start, double speedKmph) {
        List<Order> sorted = new ArrayList<>(orders);
        
        sorted.sort((o1, o2) -> {
            double ready1 = calculateReadyTime(o1, start, speedKmph);
            double ready2 = calculateReadyTime(o2, start, speedKmph);
            return Double.compare(ready1, ready2);
        });
        
        return sorted;
    }
    
    /**
     * Calculate when an order will be ready = prep_time + travel_time_from_start.
     */
    private double calculateReadyTime(Order order, GeoLocation start, double speedKmph) {
        double travelTime = timeCalculator.minutesBetween(
            start, 
            order.getRestaurant().getLocation(), 
            speedKmph
        );
        return order.getRestaurant().getAveragePreparationTimeMinutes() + travelTime;
    }
    
    /**
     * Build route by visiting orders in sequence: pickup then deliver.
     */
    private List<Stop> buildSequentialRoute(List<Order> orders, GeoLocation start, double speedKmph) {
        List<Stop> stops = new ArrayList<>();
        GeoLocation currentLocation = start;
        double currentTime = 0.0;
        int sequence = 1;
        
        for (Order order : orders) {
            // Step 1: Travel to restaurant and pickup
            GeoLocation restaurantLoc = order.getRestaurant().getLocation();
            double travelToRestaurant = timeCalculator.minutesBetween(
                currentLocation, 
                restaurantLoc, 
                speedKmph
            );
            
            double arrivalTime = currentTime + travelToRestaurant;
            double prepTime = order.getRestaurant().getAveragePreparationTimeMinutes();
            double waitTime = Math.max(0, prepTime - arrivalTime);
            double departTime = Math.max(arrivalTime, prepTime);
            
            stops.add(Stop.builder()
                .sequence(sequence++)
                .locationType(LocationType.RESTAURANT)
                .orderId(order.getOrderId())
                .location(restaurantLoc)
                .eta(round(departTime))
                .waitTime(round(waitTime))
                .build());
            
            currentTime = departTime;
            currentLocation = restaurantLoc;
            
            // Step 2: Travel to consumer and deliver
            GeoLocation consumerLoc = order.getConsumer().getLocation();
            double travelToConsumer = timeCalculator.minutesBetween(
                currentLocation, 
                consumerLoc, 
                speedKmph
            );
            
            currentTime += travelToConsumer;
            
            stops.add(Stop.builder()
                .sequence(sequence++)
                .locationType(LocationType.CONSUMER)
                .orderId(order.getOrderId())
                .location(consumerLoc)
                .eta(round(currentTime))
                .waitTime(0.0)
                .build());
            
            currentLocation = consumerLoc;
        }
        
        return stops;
    }
}

