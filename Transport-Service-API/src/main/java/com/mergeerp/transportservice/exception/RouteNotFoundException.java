package com.mergeerp.transportservice.exception;

/**
 * Route Not Found Exception
 * Thrown when a route is not found by ID
 */
public class RouteNotFoundException extends RuntimeException {
    
    public RouteNotFoundException(String message) {
        super(message);
    }
}
