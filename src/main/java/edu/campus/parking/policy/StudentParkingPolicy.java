package edu.campus.parking.policy;

import edu.campus.parking.model.Driver;
import edu.campus.parking.model.ParkingSpace;
import edu.campus.parking.model.Reservation;
import edu.campus.parking.model.SpaceCategory;
import edu.campus.parking.model.TimeSlot;
import edu.campus.parking.model.Vehicle;

import java.time.LocalDate;
import java.util.List;

/** Concrete strategy: students pay a low hourly fee, no staff spaces, one reservation at a time. */
public final class StudentParkingPolicy implements ParkingPolicy {
    static final int MAX_HOURS = 6, MAX_ACTIVE = 1, MAX_DAYS_AHEAD = 7;
    static final int HOURLY = 5, EV_HOURLY = 8, MOTORCYCLE_HOURLY = 2;

    @Override
    public String getName() { return "Student"; }

    @Override
    public String describe() {
        return "No staff-reserved spaces, max " + MAX_HOURS + " h, " + MAX_ACTIVE + " active reservation, up to "
                + MAX_DAYS_AHEAD + " days ahead. " + HOURLY + " EGP/h (EV " + EV_HOURLY + ", motorcycle "
                + MOTORCYCLE_HOURLY + ").";
    }

    @Override
    public void validate(Driver driver, Vehicle vehicle, ParkingSpace space, TimeSlot slot,
                         List<Reservation> active, LocalDate today) {
        PolicyRules.noStaffSpaces(getName(), space);
        PolicyRules.maxHours(getName(), slot, MAX_HOURS);
        PolicyRules.maxActive(getName(), driver, active.size(), MAX_ACTIVE);
        PolicyRules.maxDaysAhead(getName(), slot, today, MAX_DAYS_AHEAD);
    }

    @Override
    public int calculateFee(ParkingSpace space, TimeSlot slot) {
        int rate = space.getCategory() == SpaceCategory.EV_CHARGING ? EV_HOURLY
                : space.getCategory() == SpaceCategory.MOTORCYCLE ? MOTORCYCLE_HOURLY : HOURLY;
        return (int) (rate * slot.durationHours());
    }

    @Override
    public String toString() { return getName(); }
}
