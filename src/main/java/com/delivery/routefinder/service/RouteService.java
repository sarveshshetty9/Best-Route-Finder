package com.delivery.routefinder.service;

import com.delivery.routefinder.config.RouteProperties;
import com.delivery.routefinder.domain.RoutePlan;
import com.delivery.routefinder.domain.Stop;
import com.delivery.routefinder.dto.BestRouteRequest;
import com.delivery.routefinder.dto.BestRouteResponse;
import com.delivery.routefinder.dto.StopDto;
import com.delivery.routefinder.solver.GreedyRouteSolver;
import com.delivery.routefinder.solver.RouteSolver;
import com.delivery.routefinder.solver.SmartBatchRouteSolver;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Service for route calculation with strategy selection support.
 * Allows choosing between different solvers via API or configuration.
 */
@Service
public class RouteService {
    
    private static final Logger logger = LoggerFactory.getLogger(RouteService.class);
    private final RouteProperties routeProperties;
    private final GreedyRouteSolver greedyRouteSolver;
    private final SmartBatchRouteSolver smartBatchRouteSolver;
    
    public RouteService(RouteProperties routeProperties, 
                       GreedyRouteSolver greedyRouteSolver,
                       SmartBatchRouteSolver smartBatchRouteSolver) {
        this.routeProperties = routeProperties;
        this.greedyRouteSolver = greedyRouteSolver;
        this.smartBatchRouteSolver = smartBatchRouteSolver;
        logger.info("RouteService initialized with speed: {} km/h, default solver: {}", 
                   routeProperties.getAverageSpeedKmh(), routeProperties.getSolver());
    }
    
    public BestRouteResponse calculateBestRoute(BestRouteRequest request) {
        // Set speed from configuration
        request.setAverageSpeedKmh(routeProperties.getAverageSpeedKmh());
        
        // Select solver based on request strategy or config default
        RouteSolver solver = selectSolver(request.getStrategy());
        
        // Solve the routing problem
        RoutePlan routePlan = solver.solve(request);
        
        // Convert to response format
        List<StopDto> stopDtos = routePlan.getStops().stream()
                .map(this::toStopDto)
                .collect(Collectors.toList());
        
        return BestRouteResponse.builder()
                .totalMinutes(routePlan.getTotalMinutes())
                .stops(stopDtos)
                .build();
    }
    
    /**
     * Select the appropriate solver based on strategy.
     */
    private RouteSolver selectSolver(String requestStrategy) {
        String strategy = (requestStrategy != null && !requestStrategy.isBlank()) 
                ? requestStrategy 
                : routeProperties.getSolver();
        
        return switch (strategy.toLowerCase()) {
            case "smart-batch" -> {
                logger.debug("Using SmartBatchRouteSolver");
                yield smartBatchRouteSolver;
            }
            case "greedy" -> {
                logger.debug("Using GreedyRouteSolver");
                yield greedyRouteSolver;
            }
            default -> {
                logger.warn("Unknown strategy '{}', defaulting to GreedyRouteSolver", strategy);
                yield greedyRouteSolver;
            }
        };
    }
    
    private StopDto toStopDto(Stop stop) {
        return StopDto.builder()
                .seq(stop.getSequence())
                .type(stop.getLocationType().name())
                .orderId(stop.getOrderId())
                .eta(stop.getEta())
                .wait(stop.getWaitTime())
                .build();
    }
}

