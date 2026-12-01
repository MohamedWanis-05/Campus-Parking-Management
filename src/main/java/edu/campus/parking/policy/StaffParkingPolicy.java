package edu.campus.parking.policy;

import edu.campus.parking.model.Driver;
import edu.campus.parking.model.ParkingSpace;
import edu.campus.parking.model.Reservation;
import edu.campus.parking.model.TimeSlot;
import edu.campus.parking.model.Vehicle;

import java.time.LocalDate;
import java.util.List;

/** Concrete strategy: staff may use staff-reserved spaces, park all day, and park for free. */
public final class StaffParkingPolicy implements ParkingPolicy {
    static final int MAX_HOURS = 10, MAX_ACTIVE = 2, MAX_DAYS_AHEAD = 14;

    @Override
    public String getName() { return "Staff"; }

    @Override
    public String describe() {
        return "All spaces incl. staff-reserved, max " + MAX_HOURS + " h, max " + MAX_ACTIVE
                + " active reservations, up to " + MAX_DAYS_AHEAD + " days ahead. Free of charge.";
    }

    @Override
    public void validate(Driver driver, Vehicle vehicle, ParkingSpace space, TimeSlot slot,
                         List<Reservation> active, LocalDate today) {
        PolicyRules.maxHours(getName(), slot, MAX_HOURS);
        PolicyRules.maxActive(getName(), driver, active.size(), MAX_ACTIVE);
        PolicyRules.maxDaysAhead(getName(), slot, today, MAX_DAYS_AHEAD);
    }

    @Override
    public int calculateFee(ParkingSpace space, TimeSlot slot) { return 0; }

    @Override
    public String toString() { return getName(); }
}
