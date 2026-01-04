package com.mergeerp.transportservice.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Pick-Up Point Model
 * Represents a pick-up location and time on a route
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PickUpPoint {
    
    private String location;
    
    private String time; // Format: HH:mm (e.g., "07:30")
}
