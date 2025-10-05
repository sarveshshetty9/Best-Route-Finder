# Best Route Finder

A Spring Boot REST API for optimizing food delivery routes to minimize total delivery time.

## Problem Statement

Delivery executives need to deliver multiple food orders efficiently. This application calculates the optimal route considering:
- Geographical distances between locations
- Restaurant preparation times
- Travel time based on average speed
- Smart pickup and delivery sequencing

## Approach and Key Assumptions

### Approach
This solution implements **two routing strategies** using the Strategy Pattern:

1. **Greedy Strategy (Default):** Sorts orders by earliest ready time (prep time + travel from start), then processes each order sequentially (pick → deliver → pick → deliver). Simple, predictable, and optimal for hot food delivery.

2. **Smart Batch Strategy:** Intelligently batches nearby pickups (within 2km) before delivering, then picks up remaining orders. Better for scenarios where multiple orders can be carried together.

Both strategies use the **Haversine formula** for accurate geographical distance calculation and apply the **Template Method pattern** to share common routing logic while allowing algorithm-specific implementations.

### Key Assumptions
- All restaurants receive orders simultaneously and start preparing immediately
- Preparation times are known and fixed per order
- Average delivery speed is 20 km/h (constant, configurable)
- Delivery executive travels in straight lines (Haversine distance)

## Architecture

```
src/main/java/com/delivery/routefinder/
├── BestRouteFinderApplication.java      # Main Spring Boot application
├── config/                              # Configuration layer
│   ├── OpenApiConfig.java              # Swagger/OpenAPI documentation setup
│   ├── RouteProperties.java            # Application properties binding
│   └── SwaggerExamples.java            # Centralized API examples
├── controller/                          # REST API layer
│   └── BestRouteController.java        # Main REST endpoint
├── service/                             # Business logic layer
│   ├── RouteService.java               # Route calculation orchestration
│   ├── TravelTimeCalculator.java       # Distance/time calculations
│   └── TravelTimeService.java          # Travel time service interface
├── solver/                              # Strategy pattern for algorithms
│   ├── RouteSolver.java                # Solver interface
│   ├── BaseRouteSolver.java            # Template method base class
│   ├── GreedyRouteSolver.java          # Simple pick-deliver-pick-deliver
│   └── SmartBatchRouteSolver.java      # Intelligent batching algorithm
├── domain/                              # Core domain models
│   ├── GeoLocation.java                # Geographic coordinates with Haversine
│   ├── Order.java                      # Order entity
│   ├── Restaurant.java                 # Restaurant with prep time
│   ├── Consumer.java                   # Delivery destination
│   ├── Stop.java                       # Route stop with timing
│   ├── RoutePlan.java                  # Complete route solution
│   └── LocationType.java               # RESTAURANT or CONSUMER enum
├── dto/                                 # Data Transfer Objects
│   ├── BestRouteRequest.java           # API request
│   ├── BestRouteResponse.java          # API response
│   ├── OrderDto.java                   # Order DTO
│   ├── RestaurantDto.java              # Restaurant DTO
│   ├── ConsumerDto.java                # Consumer DTO
│   ├── LocationDto.java                # Location DTO
│   └── StopDto.java                    # Stop DTO
├── mapper/                              # DTO ↔ Domain mapping
│   └── DomainMapper.java               # Bidirectional mapper
└── exception/                           # Error handling
    ├── GlobalExceptionHandler.java     # Global exception handler
    └── ErrorResponse.java              # Standard error response
```

## Routing Algorithms

### 1. Greedy Strategy (Default)
**Pattern:** Pick → Deliver → Pick → Deliver → ...

**Best for:** Hot food delivery

**Logic:**
1. Sort orders by earliest ready time (prep time + travel from start)
2. Pick up each order in sequence
3. Deliver immediately before next pickup

**Time Complexity:** O(n log n)

### 2. Smart Batch Strategy
**Pattern:** Pick → Pick → Deliver → Deliver → Pick → Deliver

**Best for:** Groceries, packages, or multiple orders from nearby restaurants

**Logic:**
1. Pick up nearby orders together (within 2km)
2. Deliver picked orders in optimal sequence (nearest first)
3. Pick up remaining orders
4. Handles long preparation times intelligently

**Time Complexity:** O(n² log n)

**Configuration:**
```yaml
route:
  optimization:
    solver: greedy        # or "smart-batch"
    average-speed-kmh: 20
```

## Quick Start

### Prerequisites
- Java 17 or higher
- Maven 3.6+

### Build & Run

```bash
# Build the application
./build.sh

# Or manually:
export JAVA_HOME=/path/to/java
mvn clean package -DskipTests

# Run the application
./run.sh

# Or manually:
java -jar target/best-route-finder-1.0.0.jar
```

The application starts on **http://localhost:8080**

### Interactive API Documentation
Open **http://localhost:8080/swagger-ui.html** in your browser for:
- Interactive API testing
- Multiple pre-configured examples
- Complete schema documentation

## API Usage

### Endpoint: `POST /api/best-route`

### Example 1: Single Order (Greedy)
```bash
curl -X POST http://localhost:8080/api/best-route \
  -H "Content-Type: application/json" \
  -d '{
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
  }'
```

**Response:**
```json
{
  "totalMinutes": 17.1,
  "stops": [
    {
      "seq": 1,
      "type": "RESTAURANT",
      "orderId": "ORDER-001",
      "eta": 15.0,
      "wait": 13.4
    },
    {
      "seq": 2,
      "type": "CONSUMER",
      "orderId": "ORDER-001",
      "eta": 17.1,
      "wait": 0.0
    }
  ]
}
```

### Example 2: Multiple Orders (Smart Batch)
```bash
curl -X POST http://localhost:8080/api/best-route \
  -H "Content-Type: application/json" \
  -d '{
    "start": {"lat": 12.9716, "lon": 77.5946},
    "strategy": "smart-batch",
    "orders": [
      {
        "id": "ORDER-001",
        "restaurant": {"lat": 12.9745, "lon": 77.5965, "prepMinutes": 10},
        "consumer": {"lat": 12.9820, "lon": 77.6050}
      },
      {
        "id": "ORDER-002",
        "restaurant": {"lat": 12.9755, "lon": 77.5975, "prepMinutes": 12},
        "consumer": {"lat": 12.9800, "lon": 77.6020}
      },
      {
        "id": "ORDER-003",
        "restaurant": {"lat": 12.9600, "lon": 77.5850, "prepMinutes": 8},
        "consumer": {"lat": 12.9870, "lon": 77.6120}
      }
    ]
  }'
```

**Response:**
```json
{
  "totalMinutes": 37.7,
  "stops": [
    {
      "seq": 1,
      "type": "RESTAURANT",
      "orderId": "ORDER-001",
      "eta": 10.0,
      "wait": 8.9
    },
    {
      "seq": 2,
      "type": "RESTAURANT",
      "orderId": "ORDER-002",
      "eta": 12.0,
      "wait": 1.5
    },
    {
      "seq": 3,
      "type": "CONSUMER",
      "orderId": "ORDER-002",
      "eta": 14.1,
      "wait": 0.0
    },
    {
      "seq": 4,
      "type": "CONSUMER",
      "orderId": "ORDER-001",
      "eta": 15.3,
      "wait": 0.0
    },
    {
      "seq": 5,
      "type": "RESTAURANT",
      "orderId": "ORDER-003",
      "eta": 25.1,
      "wait": 0.0
    },
    {
      "seq": 6,
      "type": "CONSUMER",
      "orderId": "ORDER-003",
      "eta": 37.7,
      "wait": 0.0
    }
  ]
}
```

**Pattern:** Pick-Pick-Deliver-Deliver-Pick-Deliver (demonstrates intelligent batching)

### Response Fields Explained

- `totalMinutes`: Total time from start to completing all deliveries
- `stops`: Ordered list of stops to make
  - `seq`: Stop sequence number (1-based)
  - `type`: "RESTAURANT" (pickup) or "CONSUMER" (delivery)
  - `orderId`: Associated order ID
  - `eta`: Estimated time of arrival at this stop (minutes from start)
  - `wait`: Wait time at this stop (e.g., waiting for food preparation)

## Configuration

**File:** `src/main/resources/application.yml`

```yaml
route:
  optimization:
    average-speed-kmh: 20       # Average delivery speed
    solver: greedy              # "greedy" or "smart-batch"

server:
  port: 8080

logging:
  level:
    com.delivery: INFO
```

**Override at runtime:**
```bash
java -jar target/best-route-finder-1.0.0.jar \
  --route.optimization.solver=smart-batch \
  --route.optimization.average-speed-kmh=25
```

## Testing

### Run Unit Tests
```bash
mvn test
```

### Test Coverage
- **Domain Tests:** `GeoLocationTest` - Haversine distance calculations

## Design Patterns

1. **Strategy Pattern**: Multiple routing algorithms with runtime selection
2. **Template Method**: Common logic in `BaseRouteSolver`, specific implementations in subclasses
3. **Dependency Injection**: Spring-managed beans
4. **DTO Pattern**: Separation of API contracts from domain models

## Key Features

- **RESTful API** with comprehensive OpenAPI documentation
- **Multiple routing strategies** - simple greedy and intelligent batching
- **Geographic calculations** using Haversine formula
- **Preparation time aware** - considers when food will be ready
- **Configurable** via YAML or environment variables
- **Production-ready** with logging, validation, and error handling
- **Clean code** with SOLID principles and design patterns
- **Swagger UI** for interactive API testing
- **Extensible** architecture for adding new algorithms  

## Technology Stack

- **Java 17** - Modern Java with records and pattern matching support
- **Spring Boot 3.2.0** - Framework for production-ready applications
- **Spring Web** - REST API development
- **Lombok** - Boilerplate reduction
- **Springdoc OpenAPI** - API documentation
- **SLF4J + Logback** - Logging
- **JUnit 5** - Testing framework
- **Maven** - Build and dependency management

## Future Enhancements

- [ ] Database persistence for historical route data
- [ ] Real-time traffic data integration
- [ ] Multi-vehicle routing optimization
- [ ] WebSocket support for live route updates
- [ ] Machine learning for prep time prediction
- [ ] Multi-depot support
- [ ] Route visualization on maps
- [ ] Performance metrics dashboard

## Additional Documentation

- **API Examples:** See Swagger UI at `/swagger-ui.html`
- **Configuration:** `RouteProperties.java` and `application.yml`
- **Algorithms:** `GreedyRouteSolver.java` and `SmartBatchRouteSolver.java`

Built for efficient food delivery routing by Sarvesh Shetty.
