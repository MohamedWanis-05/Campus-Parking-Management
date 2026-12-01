package edu.campus.parking.policy;

import edu.campus.parking.model.Driver;
import edu.campus.parking.model.ParkingSpace;
import edu.campus.parking.model.Reservation;
import edu.campus.parking.model.SpaceCategory;
import edu.campus.parking.model.TimeSlot;
import edu.campus.parking.model.Vehicle;

import java.time.LocalDate;
import java.util.List;

/** Concrete strategy: visitors book short stays close to the date, at a higher hourly fee. */
public final class VisitorParkingPolicy implements ParkingPolicy {
    static final int MAX_HOURS = 3, MAX_ACTIVE = 1, MAX_DAYS_AHEAD = 2;
    static final int HOURLY = 15, EV_HOURLY = 20;

    @Override
    public String getName() { return "Visitor"; }

    @Override
    public String describe() {
        return "No staff-reserved spaces, max " + MAX_HOURS + " h, " + MAX_ACTIVE + " active reservation, up to "
                + MAX_DAYS_AHEAD + " days ahead. " + HOURLY + " EGP/h (EV " + EV_HOURLY + ").";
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
        int rate = space.getCategory() == SpaceCategory.EV_CHARGING ? EV_HOURLY : HOURLY;
        return (int) (rate * slot.durationHours());
    }

    @Override
    public String toString() { return getName(); }
}
