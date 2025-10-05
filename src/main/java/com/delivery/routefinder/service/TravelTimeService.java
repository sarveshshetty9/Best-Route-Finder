package com.delivery.routefinder.service;

import com.delivery.routefinder.domain.GeoLocation;
import org.springframework.stereotype.Service;

/**
 * Service for calculating travel times and distances between locations.
 * Uses Haversine formula to calculate distances.
 */
@Service
public class TravelTimeService implements TravelTimeCalculator {
    
    @Override
    public double minutesBetween(GeoLocation from, GeoLocation to, double speedKmph) {
        double distanceKm = from.distanceTo(to);
        return (distanceKm / speedKmph) * 60.0; // Convert hours to minutes
    }
}

