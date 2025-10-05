package com.delivery.routefinder.controller;

import com.delivery.routefinder.config.SwaggerExamples;
import com.delivery.routefinder.dto.BestRouteRequest;
import com.delivery.routefinder.dto.BestRouteResponse;
import com.delivery.routefinder.service.RouteService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * REST controller for best route calculation.
 */
@RestController
@RequestMapping("/api")
@Tag(name = "Route Optimization", description = "APIs for calculating optimal delivery routes")
public class BestRouteController {
    
    private static final Logger logger = LoggerFactory.getLogger(BestRouteController.class);
    
    private final RouteService routeService;
    
    public BestRouteController(RouteService routeService) {
        this.routeService = routeService;
    }
    
    @PostMapping("/best-route")
    @Operation(
        summary = "Calculate best delivery route", 
        description = SwaggerExamples.API_DESCRIPTION,
        requestBody = @io.swagger.v3.oas.annotations.parameters.RequestBody(
            description = "Route optimization request with orders and optional strategy",
            required = true,
            content = @Content(
                mediaType = "application/json",
                schema = @Schema(implementation = BestRouteRequest.class),
                examples = {
                    @ExampleObject(
                        name = "Single Order (Greedy)",
                        summary = "Simple single order with greedy strategy",
                        value = SwaggerExamples.SINGLE_ORDER_GREEDY
                    ),
                    @ExampleObject(
                        name = "Multiple Orders (Smart Batch)",
                        summary = "Three orders demonstrating pick-pick-deliver-deliver-pick-deliver batching pattern",
                        value = SwaggerExamples.MULTIPLE_ORDERS_SMART_BATCH
                    ),
                    @ExampleObject(
                        name = "No Strategy (Uses Default)",
                        summary = "Uses configured default strategy from application.yml",
                        value = SwaggerExamples.NO_STRATEGY_DEFAULT
                    )
                }
            )
        )
    )
    @ApiResponses(value = {
        @ApiResponse(
            responseCode = "200", 
            description = "Successfully calculated optimal route",
            content = @Content(
                mediaType = "application/json",
                schema = @Schema(implementation = BestRouteResponse.class),
                examples = @ExampleObject(
                    name = "Success Response",
                    value = SwaggerExamples.SUCCESS_RESPONSE
                )
            )
        ),
        @ApiResponse(
            responseCode = "400", 
            description = "Invalid request data (validation errors)",
            content = @Content(
                mediaType = "application/json",
                examples = @ExampleObject(
                    value = SwaggerExamples.ERROR_RESPONSE
                )
            )
        ),
        @ApiResponse(
            responseCode = "500", 
            description = "Internal server error"
        )
    })
    public ResponseEntity<BestRouteResponse> calculateBestRoute(
            @Parameter(hidden = true) @Valid @RequestBody BestRouteRequest request) {
        
        logger.info("Calculating best route for {} orders", request.getOrders().size());
        
        BestRouteResponse response = routeService.calculateBestRoute(request);
        
        logger.info("Route calculated: {} minutes, {} stops", 
                response.getTotalMinutes(), response.getStops().size());
        
        return ResponseEntity.ok(response);
    }
}
