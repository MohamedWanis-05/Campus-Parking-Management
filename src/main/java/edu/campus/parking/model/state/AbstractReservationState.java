package edu.campus.parking.model.state;

import edu.campus.parking.model.ParkingException;
import edu.campus.parking.model.Reservation;

/** Default behaviour: every transition is invalid. Concrete states override only what they allow. */
abstract class AbstractReservationState implements ReservationState {

    protected ParkingException invalid(Reservation reservation, String action) {
        return new ParkingException("Cannot " + action + " reservation " + reservation.getId()
                + " because it is " + name() + ".");
    }

    @Override
    public void checkIn(Reservation r) { throw invalid(r, "check in"); }

    @Override
    public void complete(Reservation r) { throw invalid(r, "complete"); }

    @Override
    public void cancel(Reservation r) { throw invalid(r, "cancel"); }

    @Override
    public void reinstate(Reservation r) { throw invalid(r, "reinstate"); }

    @Override
    public String toString() { return name(); }
}
