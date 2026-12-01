package edu.campus.parking.model;

import edu.campus.parking.model.state.ConfirmedState;
import edu.campus.parking.model.state.ReservationState;

import java.util.Objects;

/**
 * A reservation of a parking space for a vehicle and period.
 * <p>
 * State pattern: <b>Context</b>. Which operations are allowed and whether the space is still
 * held is delegated to the current {@link ReservationState}.
 */
public final class Reservation {
    private final String id;
    private final Driver driver;
    private final Vehicle vehicle;
    private final ParkingSpace space;
    private final TimeSlot slot;
    private final int fee;
    private final String policyName;
    private ReservationState state;

    public Reservation(String id, Driver driver, Vehicle vehicle, ParkingSpace space, TimeSlot slot,
                       int fee, String policyName) {
        this.id = Objects.requireNonNull(id);
        this.driver = Objects.requireNonNull(driver);
        this.vehicle = Objects.requireNonNull(vehicle);
        this.space = Objects.requireNonNull(space);
        this.slot = Objects.requireNonNull(slot);
        this.fee = fee;
        this.policyName = Objects.requireNonNull(policyName);
        this.state = ConfirmedState.INSTANCE;
    }

    // ----- operations delegated to the current state -----
    public void checkIn()   { state.checkIn(this); }
    public void complete()  { state.complete(this); }
    public void cancel()    { state.cancel(this); }
    public void reinstate() { state.reinstate(this); }

    /** True while this reservation occupies its space (blocks other reservations). */
    public boolean isActive() {
        return state.holdsSpace();
    }

    /** Called only by state objects. */
    public void setState(ReservationState state) {
        this.state = Objects.requireNonNull(state);
    }

    public ReservationState getState() { return state; }
    public String getStatus() { return state.name(); }
    public String getId() { return id; }
    public Driver getDriver() { return driver; }
    public Vehicle getVehicle() { return vehicle; }
    public ParkingSpace getSpace() { return space; }
    public TimeSlot getSlot() { return slot; }
    public int getFee() { return fee; }
    public String getPolicyName() { return policyName; }

    @Override
    public String toString() {
        return id + " [" + space.getId() + ", " + slot + ", " + vehicle.getPlate() + ", " + driver.getName()
                + ", " + fee + " EGP, " + state.name() + "]";
    }
}
