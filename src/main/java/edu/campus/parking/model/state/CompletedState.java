package edu.campus.parking.model.state;

/** Concrete (final) state: the vehicle left and the space was released. */
public final class CompletedState extends AbstractReservationState {
    public static final CompletedState INSTANCE = new CompletedState();

    private CompletedState() { }

    @Override
    public boolean holdsSpace() { return false; }

    @Override
    public String name() { return "COMPLETED"; }
}
