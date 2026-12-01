package edu.campus.parking.model.state;

import edu.campus.parking.model.ParkingException;
import edu.campus.parking.model.Reservation;

/** Concrete state: the vehicle is in the space. It can only be completed (vehicle leaves). */
public final class ParkedState extends AbstractReservationState {
    public static final ParkedState INSTANCE = new ParkedState();

    private ParkedState() { }

    @Override
    public void complete(Reservation r) { r.setState(CompletedState.INSTANCE); }

    @Override
    public void cancel(Reservation r) {
        throw new ParkingException("Reservation " + r.getId()
                + " is in use (PARKED); complete it when the vehicle leaves instead of cancelling.");
    }

    @Override
    public boolean holdsSpace() { return true; }

    @Override
    public String name() { return "PARKED"; }
}
