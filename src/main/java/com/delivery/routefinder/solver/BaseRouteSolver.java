package com.delivery.routefinder.solver;

import com.delivery.routefinder.domain.GeoLocation;
import com.delivery.routefinder.domain.Order;
import com.delivery.routefinder.domain.RoutePlan;
import com.delivery.routefinder.domain.Stop;
import com.delivery.routefinder.dto.BestRouteRequest;
import com.delivery.routefinder.mapper.DomainMapper;
import com.delivery.routefinder.service.TravelTimeCalculator;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;

/**
 * Base class for route solvers that provides common functionality.
 */
public abstract class BaseRouteSolver implements RouteSolver {

    protected final Logger logger = LoggerFactory.getLogger(getClass());
    protected final TravelTimeCalculator timeCalculator;
    protected final DomainMapper domainMapper;

    protected BaseRouteSolver(TravelTimeCalculator timeCalculator, DomainMapper domainMapper) {
        this.timeCalculator = timeCalculator;
        this.domainMapper = domainMapper;
    }

    @Override
    public RoutePlan solve(BestRouteRequest request) {
        // Handle empty orders
        if (request.getOrders().isEmpty()) {
            return new RoutePlan(List.of(), 0);
        }

        logger.info("{} solving for {} orders", getClass().getSimpleName(), request.getOrders().size());
        
        // Convert DTOs to domain objects (common preprocessing)
        List<Order> orders = request.getOrders().stream()
                .map(domainMapper::toDomain)
                .toList();
        
        GeoLocation startLocation = domainMapper.toDomain(request.getStart());
        double speedKmph = request.getAverageSpeedKmh();

        // Delegate to specific solver implementation
        List<Stop> stops = buildRoute(orders, startLocation, speedKmph);
        
        // Calculate total time (common postprocessing)
        double totalTime = stops.isEmpty() ? 0 : stops.get(stops.size() - 1).getEta();
        
        logger.info("{} completed: {} stops, {:.1f} minutes", 
                    getClass().getSimpleName(), stops.size(), totalTime);
        
        return new RoutePlan(stops, totalTime);
    }

    /**
     * Build the route using the specific algorithm implementation.
     * Each solver implements this method with its own strategy.
     * 
     * @param orders List of orders to deliver
     * @param start Starting location
     * @param speedKmph Average speed in km/h
     * @return List of stops representing the optimized route
     */
    protected abstract List<Stop> buildRoute(List<Order> orders, GeoLocation start, double speedKmph);
    
    /**
     * Utility method to round to 1 decimal place.
     */
    protected double round(double value) {
        return Math.round(value * 10.0) / 10.0;
    }
}

