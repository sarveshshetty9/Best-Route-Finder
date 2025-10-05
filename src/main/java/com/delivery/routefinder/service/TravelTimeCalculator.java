package com.delivery.routefinder.service;

import com.delivery.routefinder.domain.GeoLocation;

/**
 * Interface for calculating travel times between locations.
 * This abstraction allows for different implementations (haversine, road network, etc.)
 */
public interface TravelTimeCalculator {
    
    /**
     * Calculate travel time in minutes between two locations.
     * 
     * @param from Starting location
     * @param to Destination location
     * @param speedKmph Average speed in km/h
     * @return Travel time in minutes
     */
    double minutesBetween(GeoLocation from, GeoLocation to, double speedKmph);
}

