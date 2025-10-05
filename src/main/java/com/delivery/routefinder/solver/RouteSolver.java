package com.delivery.routefinder.solver;

import com.delivery.routefinder.dto.BestRouteRequest;
import com.delivery.routefinder.domain.RoutePlan;

/**
 * Interface for route optimization solvers.
 * Implementations can use different algorithms (exact, heuristic, ML-based, etc.)
 */
public interface RouteSolver {
    /**
     * Solve the pickup and delivery routing problem.
     * @param request The route request with orders and constraints
     * @return Optimized route plan with stops and total time
     */
    RoutePlan solve(BestRouteRequest request);
}

