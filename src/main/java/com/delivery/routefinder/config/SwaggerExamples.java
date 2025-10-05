package com.delivery.routefinder.config;

/**
 * Centralized Swagger examples for API documentation.
 * Keeps controller code clean and examples maintainable.
 */
public class SwaggerExamples {

    public static final String SINGLE_ORDER_GREEDY = """
        {
          "start": {
            "lat": 12.9716,
            "lon": 77.5946
          },
          "strategy": "greedy",
          "orders": [
            {
              "id": "ORDER-001",
              "restaurant": {
                "lat": 12.9750,
                "lon": 77.5980,
                "prepMinutes": 15
              },
              "consumer": {
                "lat": 12.9800,
                "lon": 77.6020
              }
            }
          ]
        }
        """;

    public static final String MULTIPLE_ORDERS_SMART_BATCH = """
        {
          "start": {
            "lat": 12.9716,
            "lon": 77.5946
          },
          "strategy": "smart-batch",
          "orders": [
            {
              "id": "ORDER-001",
              "restaurant": {
                "lat": 12.9745,
                "lon": 77.5965,
                "prepMinutes": 10
              },
              "consumer": {
                "lat": 12.9820,
                "lon": 77.6050
              }
            },
            {
              "id": "ORDER-002",
              "restaurant": {
                "lat": 12.9755,
                "lon": 77.5975,
                "prepMinutes": 12
              },
              "consumer": {
                "lat": 12.9800,
                "lon": 77.6020
              }
            },
            {
              "id": "ORDER-003",
              "restaurant": {
                "lat": 12.9600,
                "lon": 77.5850,
                "prepMinutes": 8
              },
              "consumer": {
                "lat": 12.9870,
                "lon": 77.6120
              }
            }
          ]
        }
        """;

    public static final String NO_STRATEGY_DEFAULT = """
        {
          "start": {
            "lat": 12.9716,
            "lon": 77.5946
          },
          "orders": [
            {
              "id": "ORDER-001",
              "restaurant": {
                "lat": 12.9750,
                "lon": 77.5980,
                "prepMinutes": 12
              },
              "consumer": {
                "lat": 12.9800,
                "lon": 77.6020
              }
            }
          ]
        }
        """;

    public static final String SUCCESS_RESPONSE = """
        {
          "totalMinutes": 31.5,
          "stops": [
            {
              "seq": 1,
              "type": "RESTAURANT",
              "orderId": "ORDER-003",
              "eta": 8.0,
              "wait": 7.1
            },
            {
              "seq": 2,
              "type": "CONSUMER",
              "orderId": "ORDER-003",
              "eta": 9.9,
              "wait": 0.0
            },
            {
              "seq": 3,
              "type": "RESTAURANT",
              "orderId": "ORDER-001",
              "eta": 15.0,
              "wait": 3.9
            },
            {
              "seq": 4,
              "type": "CONSUMER",
              "orderId": "ORDER-001",
              "eta": 17.1,
              "wait": 0.0
            }
          ]
        }
        """;

    public static final String ERROR_RESPONSE = """
        {
          "timestamp": "2025-10-05T13:45:00",
          "status": 400,
          "error": "Bad Request",
          "message": "At least one order is required"
        }
        """;

    public static final String API_DESCRIPTION = """
        Calculate the optimal route for delivering multiple orders.
        
        **Features:**
        - Supports multiple routing strategies (greedy, smart-batch)
        - Considers restaurant preparation times
        - Minimizes total delivery time
        - Returns step-by-step route with ETAs
        
        **Strategies:**
        - `greedy`: Simple pick-deliver-pick-deliver (best for hot food)
        - `smart-batch`: Intelligent batching for efficiency (best for groceries/packages)
        
        If strategy is not provided, uses default from configuration.
        """;
}

