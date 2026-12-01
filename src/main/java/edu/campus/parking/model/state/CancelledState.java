package edu.campus.parking.model.state;

import edu.campus.parking.model.Reservation;

/** Concrete state: cancelled, space released. Only an undo can reinstate it. */
public final class CancelledState extends AbstractReservationState {
    public static final CancelledState INSTANCE = new CancelledState();

    private CancelledState() { }

    @Override
    public void reinstate(Reservation r) { r.setState(ConfirmedState.INSTANCE); }

    @Override
    public boolean holdsSpace() { return false; }

    @Override
    public String name() { return "CANCELLED"; }
}
