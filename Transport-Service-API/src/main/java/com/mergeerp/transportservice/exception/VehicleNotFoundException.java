package com.mergeerp.transportservice.exception;

/**
 * Vehicle Not Found Exception
 * Thrown when a vehicle is not found by ID or registration number
 */
public class VehicleNotFoundException extends RuntimeException {
    
    public VehicleNotFoundException(String message) {
        super(message);
    }
}
