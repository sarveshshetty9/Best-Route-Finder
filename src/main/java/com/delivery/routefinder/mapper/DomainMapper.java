package com.delivery.routefinder.mapper;

import com.delivery.routefinder.domain.*;
import com.delivery.routefinder.dto.*;
import org.springframework.stereotype.Component;

/**
 * Mapper for converting DTOs to domain objects.
 * Separates conversion logic from DTOs (SRP and DIP).
 */
@Component
public class DomainMapper {
    
    /**
     * Convert OrderDto to Order domain object.
     */
    public Order toDomain(OrderDto dto) {
        Restaurant restaurant = Restaurant.builder()
                .id("R-" + dto.getId())
                .name("Restaurant for " + dto.getId())
                .location(toGeoLocation(dto.getRestaurant().getLat(), dto.getRestaurant().getLon()))
                .averagePreparationTimeMinutes(dto.getRestaurant().getPrepMinutes())
                .build();
        
        Consumer consumer = Consumer.builder()
                .id("C-" + dto.getId())
                .name("Consumer for " + dto.getId())
                .location(toGeoLocation(dto.getConsumer().getLat(), dto.getConsumer().getLon()))
                .build();
        
        return Order.builder()
                .orderId(dto.getId())
                .restaurant(restaurant)
                .consumer(consumer)
                .build();
    }
    
    /**
     * Convert LocationDto to GeoLocation domain object.
     */
    public GeoLocation toDomain(LocationDto dto) {
        return GeoLocation.builder()
                .latitude(dto.getLat())
                .longitude(dto.getLon())
                .build();
    }
    
    /**
     * Create GeoLocation from lat/lon coordinates.
     */
    private GeoLocation toGeoLocation(double lat, double lon) {
        return GeoLocation.builder()
                .latitude(lat)
                .longitude(lon)
                .build();
    }
}

