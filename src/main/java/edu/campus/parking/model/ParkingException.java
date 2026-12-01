package edu.campus.parking.model;

/** Thrown when a parking operation is invalid (conflict, category rule, policy, bad state change...). */
public class ParkingException extends RuntimeException {
    public ParkingException(String message) {
        super(message);
    }
}
