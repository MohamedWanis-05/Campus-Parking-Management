package edu.campus.booking.model;

/** Thrown when a booking operation is invalid (conflict, policy violation, bad state change...). */
public class BookingException extends RuntimeException {
    public BookingException(String message) {
        super(message);
    }
}
