package edu.campus.booking.model.state;

/** Concrete (final) state: the booking finished and its slot was released. */
public final class CompletedState extends AbstractBookingState {
    public static final CompletedState INSTANCE = new CompletedState();

    private CompletedState() { }

    @Override
    public boolean holdsSlot() { return false; }

    @Override
    public String name() { return "COMPLETED"; }
}
