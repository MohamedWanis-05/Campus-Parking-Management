package edu.campus.booking.policy;

import edu.campus.booking.model.Booking;
import edu.campus.booking.model.BookingException;
import edu.campus.booking.model.Facility;
import edu.campus.booking.model.FacilityType;
import edu.campus.booking.model.TimeSlot;
import edu.campus.booking.model.User;

import java.time.LocalDate;
import java.util.List;

/** Concrete strategy: normal semester rules for students. */
public final class StudentStandardPolicy implements BookingPolicy {
    static final int MAX_HOURS = 2;
    static final int MAX_ACTIVE = 2;
    static final int MAX_DAYS_AHEAD = 7;

    @Override
    public String getName() { return "Student standard"; }

    @Override
    public String describe() {
        return "Max " + MAX_HOURS + " h per booking, max " + MAX_ACTIVE + " active bookings, book up to "
                + MAX_DAYS_AHEAD + " days ahead, meeting rooms are reserved for staff.";
    }

    @Override
    public void validate(User user, Facility facility, TimeSlot slot,
                         List<Booking> userActiveBookings, LocalDate today) {
        if (facility.getType() == FacilityType.MEETING_ROOM) {
            throw new BookingException(getName() + " policy: students cannot book meeting rooms.");
        }
        if (slot.durationMinutes() > MAX_HOURS * 60L) {
            throw new BookingException(getName() + " policy: a booking may last at most " + MAX_HOURS + " hours.");
        }
        if (userActiveBookings.size() >= MAX_ACTIVE) {
            throw new BookingException(getName() + " policy: " + user.getName() + " already holds "
                    + MAX_ACTIVE + " active bookings.");
        }
        if (slot.getDate().isAfter(today.plusDays(MAX_DAYS_AHEAD))) {
            throw new BookingException(getName() + " policy: bookings open only " + MAX_DAYS_AHEAD + " days ahead.");
        }
    }

    @Override
    public String toString() { return getName(); }
}
