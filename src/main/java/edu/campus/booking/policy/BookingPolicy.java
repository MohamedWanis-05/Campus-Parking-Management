package edu.campus.booking.policy;

import edu.campus.booking.model.Booking;
import edu.campus.booking.model.BookingException;
import edu.campus.booking.model.Facility;
import edu.campus.booking.model.TimeSlot;
import edu.campus.booking.model.User;

import java.time.LocalDate;
import java.util.List;

/**
 * Strategy pattern: <b>Strategy</b> interface.
 * <p>
 * A booking policy encapsulates the business rules that differ between user groups or
 * periods of the year (maximum duration, how many bookings a user may hold, how far ahead
 * they may book and which facility types are allowed). {@code BookingService} (the
 * <b>Context</b>) asks the {@link PolicyRegistry} for the current policy of the user's category
 * and calls {@link #validate}; it never needs to know which concrete policy it is using.
 */
public interface BookingPolicy {

    /** Short unique name shown in the UI. */
    String getName();

    /** Human readable summary of the rules. */
    String describe();

    /**
     * @param userActiveBookings the user's bookings that currently hold a slot
     * @throws BookingException describing the violated rule
     */
    void validate(User user, Facility facility, TimeSlot slot,
                  List<Booking> userActiveBookings, LocalDate today);
}
