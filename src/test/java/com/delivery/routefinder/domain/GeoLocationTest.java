package com.delivery.routefinder.domain;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for GeoLocation class.
 */
class GeoLocationTest {
    
    @Test
    void testDistanceToSameLocation() {
        GeoLocation location1 = GeoLocation.builder()
                .latitude(12.9716)
                .longitude(77.5946)
                .build();
        
        GeoLocation location2 = GeoLocation.builder()
                .latitude(12.9716)
                .longitude(77.5946)
                .build();
        
        double distance = location1.distanceTo(location2);
        assertEquals(0.0, distance, 0.01, "Distance to same location should be 0");
    }
    
    @Test
    void testDistanceBetweenKnownLocations() {
        // Bangalore coordinates
        GeoLocation bangalore = GeoLocation.builder()
                .latitude(12.9716)
                .longitude(77.5946)
                .build();
        
        // Mysore coordinates (approximately 140 km from Bangalore)
        GeoLocation mysore = GeoLocation.builder()
                .latitude(12.2958)
                .longitude(76.6394)
                .build();
        
        double distance = bangalore.distanceTo(mysore);
        
        // Distance should be approximately 128 km (actual Haversine distance)
        assertTrue(distance > 120 && distance < 135, 
                "Distance between Bangalore and Mysore should be around 128 km, got: " + distance);
    }
    
    @Test
    void testDistanceIsSymmetric() {
        GeoLocation location1 = GeoLocation.builder()
                .latitude(12.9716)
                .longitude(77.5946)
                .build();
        
        GeoLocation location2 = GeoLocation.builder()
                .latitude(13.0827)
                .longitude(80.2707)
                .build();
        
        double distance1to2 = location1.distanceTo(location2);
        double distance2to1 = location2.distanceTo(location1);
        
        assertEquals(distance1to2, distance2to1, 0.01, "Distance should be symmetric");
    }
}

