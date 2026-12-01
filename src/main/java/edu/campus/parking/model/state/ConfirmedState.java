package edu.campus.parking.model.state;

import edu.campus.parking.model.Reservation;

/** Concrete state: reserved, vehicle not yet arrived. The space is held. */
public final class ConfirmedState extends AbstractReservationState {
    public static final ConfirmedState INSTANCE = new ConfirmedState();

    private ConfirmedState() { }

    @Override
    public void checkIn(Reservation r) { r.setState(ParkedState.INSTANCE); }

    @Override
    public void complete(Reservation r) { r.setState(CompletedState.INSTANCE); }

    @Override
    public void cancel(Reservation r) { r.setState(CancelledState.INSTANCE); }

    @Override
    public boolean holdsSpace() { return true; }

    @Override
    public String name() { return "CONFIRMED"; }
}
