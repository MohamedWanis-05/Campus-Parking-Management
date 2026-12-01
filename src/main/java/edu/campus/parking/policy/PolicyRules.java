package edu.campus.parking.policy;

import edu.campus.parking.model.Driver;
import edu.campus.parking.model.ParkingException;
import edu.campus.parking.model.ParkingSpace;
import edu.campus.parking.model.SpaceCategory;
import edu.campus.parking.model.TimeSlot;

import java.time.LocalDate;

/** Small reusable checks shared by the concrete policies (keeps each policy short and readable). */
final class PolicyRules {
    private PolicyRules() { }

    static void maxHours(String policy, TimeSlot slot, int hours) {
        if (slot.durationMinutes() > hours * 60L) {
            throw new ParkingException(policy + " policy: a reservation may last at most " + hours + " hours.");
        }
    }

    static void maxActive(String policy, Driver driver, int active, int max) {
        if (active >= max) {
            throw new ParkingException(policy + " policy: " + driver.getName() + " already holds " + active
                    + " active reservation(s) (limit " + max + ").");
        }
    }

    static void maxDaysAhead(String policy, TimeSlot slot, LocalDate today, int days) {
        if (slot.getDate().isAfter(today.plusDays(days))) {
            throw new ParkingException(policy + " policy: reservations open only " + days + " day(s) ahead.");
        }
    }

    static void noStaffSpaces(String policy, ParkingSpace space) {
        if (space.getCategory() == SpaceCategory.STAFF_RESERVED) {
            throw new ParkingException(policy + " policy: staff-reserved spaces are for staff only.");
        }
    }
}
