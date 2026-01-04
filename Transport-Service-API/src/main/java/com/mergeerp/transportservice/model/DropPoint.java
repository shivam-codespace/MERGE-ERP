package com.mergeerp.transportservice.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Drop Point Model
 * Represents a drop-off location and time on a route
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DropPoint {
    
    private String location;
    
    private String time; // Format: HH:mm (e.g., "15:30")
}
