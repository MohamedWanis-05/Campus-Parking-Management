package edu.campus.booking.event;

import edu.campus.booking.model.Booking;
import edu.campus.booking.model.User;

import java.time.LocalDateTime;
import java.util.Objects;
import java.util.Optional;

/** Immutable description of something that happened to a booking (or a rejected request). */
public final class BookingEvent {
    private final BookingEventType type;
    private final Booking booking;   // null for REJECTED events
    private final User user;
    private final String message;
    private final LocalDateTime timestamp;

    public BookingEvent(BookingEventType type, Booking booking, User user, String message, LocalDateTime timestamp) {
        this.type = Objects.requireNonNull(type);
        this.booking = booking;
        this.user = user;
        this.message = Objects.requireNonNull(message);
        this.timestamp = Objects.requireNonNull(timestamp);
    }

    public BookingEventType getType() { return type; }
    public Optional<Booking> getBooking() { return Optional.ofNullable(booking); }
    public Optional<User> getUser() { return Optional.ofNullable(user); }
    public String getMessage() { return message; }
    public LocalDateTime getTimestamp() { return timestamp; }

    @Override
    public String toString() {
        return type + ": " + message;
    }
}
