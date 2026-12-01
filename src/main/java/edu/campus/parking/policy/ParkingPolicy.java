package edu.campus.parking.policy;

import edu.campus.parking.model.Driver;
import edu.campus.parking.model.ParkingException;
import edu.campus.parking.model.ParkingSpace;
import edu.campus.parking.model.Reservation;
import edu.campus.parking.model.TimeSlot;
import edu.campus.parking.model.Vehicle;

import java.time.LocalDate;
import java.util.List;

/**
 * Strategy pattern: <b>Strategy</b> interface.
 * <p>
 * A parking policy encapsulates the allocation and fee rules that differ between driver
 * groups (staff, students, visitors) or special days (campus events): which space categories
 * may be used, how long and how far ahead, how many reservations at once, and the fee.
 * {@code ParkingService} (the <b>Context</b>) gets the policy currently assigned to the
 * driver's category from the {@link PolicyRegistry} and never depends on a concrete class.
 */
public interface ParkingPolicy {

    String getName();

    String describe();

    /**
     * Allocation rules.
     * @param activeReservations the driver's reservations that currently hold a space
     * @throws ParkingException describing the violated rule
     */
    void validate(Driver driver, Vehicle vehicle, ParkingSpace space, TimeSlot slot,
                  List<Reservation> activeReservations, LocalDate today);

    /** Fee rule, in EGP. */
    int calculateFee(ParkingSpace space, TimeSlot slot);
}
