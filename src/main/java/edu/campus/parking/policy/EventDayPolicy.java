package edu.campus.parking.policy;

import edu.campus.parking.model.Driver;
import edu.campus.parking.model.ParkingSpace;
import edu.campus.parking.model.Reservation;
import edu.campus.parking.model.TimeSlot;
import edu.campus.parking.model.Vehicle;

import java.time.LocalDate;
import java.util.List;

/**
 * Concrete strategy for campus event days (graduation, open day): a flat fee per reservation,
 * short stays and no staff spaces. It can be assigned to any driver category at runtime.
 */
public final class EventDayPolicy implements ParkingPolicy {
    static final int MAX_HOURS = 4, MAX_ACTIVE = 1, MAX_DAYS_AHEAD = 1, FLAT_FEE = 50;

    @Override
    public String getName() { return "Event day"; }

    @Override
    public String describe() {
        return "Flat " + FLAT_FEE + " EGP per reservation, no staff-reserved spaces, max " + MAX_HOURS + " h, "
                + MAX_ACTIVE + " active reservation, today or tomorrow only.";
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
    public int calculateFee(ParkingSpace space, TimeSlot slot) { return FLAT_FEE; }

    @Override
    public String toString() { return getName(); }
}
