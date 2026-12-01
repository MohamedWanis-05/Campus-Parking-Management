package edu.campus.parking.event;

import edu.campus.parking.model.Driver;
import edu.campus.parking.model.Reservation;

import java.time.LocalDateTime;
import java.util.Objects;
import java.util.Optional;

/** Immutable description of a change to a reservation (or of a rejected request). */
public final class ParkingEvent {
    private final ParkingEventType type;
    private final Reservation reservation; // null when a new request was rejected
    private final Driver driver;
    private final String message;
    private final LocalDateTime timestamp;

    public ParkingEvent(ParkingEventType type, Reservation reservation, Driver driver, String message,
                        LocalDateTime timestamp) {
        this.type = Objects.requireNonNull(type);
        this.reservation = reservation;
        this.driver = driver;
        this.message = Objects.requireNonNull(message);
        this.timestamp = Objects.requireNonNull(timestamp);
    }

    public ParkingEventType getType() { return type; }
    public Optional<Reservation> getReservation() { return Optional.ofNullable(reservation); }
    public Optional<Driver> getDriver() { return Optional.ofNullable(driver); }
    public String getMessage() { return message; }
    public LocalDateTime getTimestamp() { return timestamp; }

    @Override
    public String toString() {
        return type + ": " + message;
    }
}
