package com.delivery.routefinder.domain;

import lombok.Builder;
import lombok.Value;

/**
 * Represents a single stop in an optimized route.
 */
@Value
@Builder
public class Stop {
    /** Sequence number of this stop in the route */
    int sequence;
    
    /** Type of location (RESTAURANT or CONSUMER) */
    LocationType locationType;
    
    /** ID of the order associated with this stop */
    String orderId;
    
    /** Estimated time of arrival/departure at this stop (minutes from start) */
    double eta;
    
    /** Wait time at this stop (minutes) */
    double waitTime;
    
    /** Geographic location of this stop */
    GeoLocation location;
}

