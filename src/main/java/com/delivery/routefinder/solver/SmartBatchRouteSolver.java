package com.delivery.routefinder.solver;

import com.delivery.routefinder.domain.*;
import com.delivery.routefinder.mapper.DomainMapper;
import com.delivery.routefinder.service.TravelTimeCalculator;
import org.springframework.stereotype.Service;

import java.util.*;

/**
 * Smart batching solver that allows picking up multiple orders before delivering.
 * 
 * Strategy:
 * 1. Sort orders by "earliest ready time"
 * 2. Pick up multiple nearby orders if they're close and ready soon
 * 3. Deliver picked orders in optimal sequence (nearest first)
 * 
 * This is more realistic for actual delivery scenarios where drivers batch pickups.
 * 
 * Time Complexity: O(N² log N)
 * Space Complexity: O(N)
 */
@Service
public class SmartBatchRouteSolver extends BaseRouteSolver {

    private static final double MAX_DETOUR_KM = 2.0;   // Max detour to pick up another order
    private static final int MAX_BATCH_SIZE = 3;       // Max orders to carry at once

    public SmartBatchRouteSolver(TravelTimeCalculator timeCalculator, DomainMapper domainMapper) {
        super(timeCalculator, domainMapper);
    }

    @Override
    protected List<Stop> buildRoute(List<Order> orders, GeoLocation start, double speedKmph) {
        return buildSmartRoute(orders, start, speedKmph);
    }
    
    /**
     * Build route with intelligent batching:
     * - Pick up nearby orders together if efficient
     * - Deliver picked orders before picking more
     */
    private List<Stop> buildSmartRoute(List<Order> orders, GeoLocation start, double speedKmph) {
        List<Stop> stops = new ArrayList<>();
        GeoLocation currentLocation = start;
        double currentTime = 0.0;
        int sequence = 1;
        
        Set<String> pickedOrders = new HashSet<>();    // Orders currently in hand
        Set<String> deliveredOrders = new HashSet<>(); // Orders already delivered
        
        while (deliveredOrders.size() < orders.size()) {
            
            // Decision: Should we pick up or deliver?
            // Priority: If we have picked orders, deliver them first UNLESS the next pickup is very close
            
            Order nextPickup = findNextPickup(orders, currentLocation, currentTime, 
                                             pickedOrders, deliveredOrders, speedKmph);
            
            boolean shouldPickup = false;
            
            if (nextPickup != null && pickedOrders.size() < MAX_BATCH_SIZE) {
                if (pickedOrders.isEmpty()) {
                    // No orders in hand, always pick up
                    shouldPickup = true;
                } else {
                    // Have orders in hand - only pick up if it's VERY close (batching optimization)
                    GeoLocation restaurantLoc = nextPickup.getRestaurant().getLocation();
                    double distanceToPickup = currentLocation.distanceTo(restaurantLoc);
                    shouldPickup = (distanceToPickup <= MAX_DETOUR_KM);
                }
            }
            
            if (shouldPickup) {
                // PICKUP: Go to restaurant and collect order
                GeoLocation restaurantLoc = nextPickup.getRestaurant().getLocation();
                double travelTime = timeCalculator.minutesBetween(currentLocation, restaurantLoc, speedKmph);
                double arrivalTime = currentTime + travelTime;
                double prepTime = nextPickup.getRestaurant().getAveragePreparationTimeMinutes();
                double waitTime = Math.max(0, prepTime - arrivalTime);
                double departTime = Math.max(arrivalTime, prepTime);
                
                stops.add(Stop.builder()
                    .sequence(sequence++)
                    .locationType(LocationType.RESTAURANT)
                    .orderId(nextPickup.getOrderId())
                    .location(restaurantLoc)
                    .eta(round(departTime))
                    .waitTime(round(waitTime))
                    .build());
                
                currentTime = departTime;
                currentLocation = restaurantLoc;
                pickedOrders.add(nextPickup.getOrderId());
                
            } else {
                // DELIVER: Deliver the closest picked order
                Order nextDelivery = findClosestPickedOrder(orders, currentLocation, pickedOrders);
                
                if (nextDelivery != null) {
                    // DELIVERY: Take order to consumer
                    GeoLocation consumerLoc = nextDelivery.getConsumer().getLocation();
                    double travelTime = timeCalculator.minutesBetween(currentLocation, consumerLoc, speedKmph);
                    currentTime += travelTime;
                    
                    stops.add(Stop.builder()
                        .sequence(sequence++)
                        .locationType(LocationType.CONSUMER)
                        .orderId(nextDelivery.getOrderId())
                        .location(consumerLoc)
                        .eta(round(currentTime))
                        .waitTime(0.0)
                        .build());
                    
                    currentLocation = consumerLoc;
                    pickedOrders.remove(nextDelivery.getOrderId());
                    deliveredOrders.add(nextDelivery.getOrderId());
                } else {
                    // Safety: shouldn't happen, but break if stuck
                    logger.warn("No valid next move found - breaking loop");
                    break;
                }
            }
        }
        
        return stops;
    }
    
    /**
     * Find the next best order to pick up.
     * 
     * Strategy:
     * - If we have picked orders, only batch if the next pickup is very close (batching)
     * - If we have no picked orders, pick up the earliest-ready order
     * - Avoid excessive waiting, but allow it if it's the only remaining order
     */
    private Order findNextPickup(List<Order> orders, GeoLocation currentLoc, double currentTime,
                                 Set<String> picked, Set<String> delivered, double speedKmph) {
        
        Order best = null;
        double bestScore = Double.POSITIVE_INFINITY;
        
        // Count remaining orders to pick up
        int remainingOrders = orders.size() - delivered.size() - picked.size();
        
        for (Order order : orders) {
            String orderId = order.getOrderId();
            
            // Skip if already picked or delivered
            if (picked.contains(orderId) || delivered.contains(orderId)) {
                continue;
            }
            
            GeoLocation restaurantLoc = order.getRestaurant().getLocation();
            double distance = currentLoc.distanceTo(restaurantLoc);
            double travelTime = timeCalculator.minutesBetween(currentLoc, restaurantLoc, speedKmph);
            double arrivalTime = currentTime + travelTime;
            double prepTime = order.getRestaurant().getAveragePreparationTimeMinutes();
            double waitTime = Math.max(0, prepTime - arrivalTime);
            
            // If we're already carrying orders, only batch if it's very close
            if (!picked.isEmpty() && distance > MAX_DETOUR_KM) {
                continue;
            }
            
            // Skip orders with excessive wait time, UNLESS:
            // 1. It's the only remaining order, OR
            // 2. We have no picked orders and need to pick something
            boolean allowLongWait = (remainingOrders == 1) || picked.isEmpty();
            if (waitTime > 10.0 && !allowLongWait) {
                continue;
            }
            
            // Score = ready_time + travel_time (earlier ready + closer = better)
            double score = prepTime + travelTime;
            
            if (score < bestScore) {
                bestScore = score;
                best = order;
            }
        }
        
        return best;
    }
    
    /**
     * Find the closest consumer among picked orders.
     * Deliver nearest first to minimize time.
     */
    private Order findClosestPickedOrder(List<Order> orders, GeoLocation currentLoc, 
                                        Set<String> pickedOrderIds) {
        Order closest = null;
        double minDistance = Double.POSITIVE_INFINITY;
        
        for (Order order : orders) {
            if (pickedOrderIds.contains(order.getOrderId())) {
                GeoLocation consumerLoc = order.getConsumer().getLocation();
                double distance = currentLoc.distanceTo(consumerLoc);
                
                if (distance < minDistance) {
                    minDistance = distance;
                    closest = order;
                }
            }
        }
        
        return closest;
    }
}

