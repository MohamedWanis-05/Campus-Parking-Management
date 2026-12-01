package edu.campus.booking.policy;

import edu.campus.booking.model.Booking;
import edu.campus.booking.model.BookingException;
import edu.campus.booking.model.Facility;
import edu.campus.booking.model.FacilityType;
import edu.campus.booking.model.TimeSlot;
import edu.campus.booking.model.User;

import java.time.LocalDate;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;

/**
 * Concrete strategy: strict rules used during the exam period, when study space is scarce.
 * It can be swapped in for any user category at runtime without touching other code.
 */
public final class ExamPeriodPolicy implements BookingPolicy {
    static final int MAX_HOURS = 3;
    static final int MAX_ACTIVE = 1;
    static final int MAX_DAYS_AHEAD = 3;
    private static final Set<FacilityType> ALLOWED = EnumSet.of(FacilityType.STUDY_ROOM, FacilityType.COMPUTER_LAB);

    @Override
    public String getName() { return "Exam period"; }

    @Override
    public String describe() {
        return "Only study rooms and computer labs, max " + MAX_HOURS + " h per booking, max "
                + MAX_ACTIVE + " active booking, book up to " + MAX_DAYS_AHEAD + " days ahead.";
    }

    @Override
    public void validate(User user, Facility facility, TimeSlot slot,
                         List<Booking> userActiveBookings, LocalDate today) {
        if (!ALLOWED.contains(facility.getType())) {
            throw new BookingException(getName() + " policy: only study rooms and computer labs can be booked.");
        }
        if (slot.durationMinutes() > MAX_HOURS * 60L) {
            throw new BookingException(getName() + " policy: a booking may last at most " + MAX_HOURS + " hours.");
        }
        if (userActiveBookings.size() >= MAX_ACTIVE) {
            throw new BookingException(getName() + " policy: only " + MAX_ACTIVE
                    + " active booking per person during exams.");
        }
        if (slot.getDate().isAfter(today.plusDays(MAX_DAYS_AHEAD))) {
            throw new BookingException(getName() + " policy: bookings open only " + MAX_DAYS_AHEAD + " days ahead.");
        }
    }

    @Override
    public String toString() { return getName(); }
}
