package edu.campus.booking.model;

import edu.campus.booking.model.state.BookingState;
import edu.campus.booking.model.state.ConfirmedState;

import java.util.Objects;

/**
 * A reservation of a facility for a time slot.
 * <p>
 * State pattern: <b>Context</b>. The booking's lifecycle behaviour (which transitions are
 * allowed and whether the slot is still held) is delegated to its current {@link BookingState}.
 */
public final class Booking {
    private final String id;
    private final User user;
    private final Facility facility;
    private final TimeSlot slot;
    private final int attendees;
    private BookingState state;

    public Booking(String id, User user, Facility facility, TimeSlot slot, int attendees) {
        this.id = Objects.requireNonNull(id);
        this.user = Objects.requireNonNull(user);
        this.facility = Objects.requireNonNull(facility);
        this.slot = Objects.requireNonNull(slot);
        this.attendees = attendees;
        this.state = ConfirmedState.INSTANCE;
    }

    // ----- operations delegated to the current state -----
    public void checkIn()   { state.checkIn(this); }
    public void complete()  { state.complete(this); }
    public void cancel()    { state.cancel(this); }
    public void reinstate() { state.reinstate(this); }

    /** True while this booking occupies its facility slot (blocks other bookings). */
    public boolean isActive() {
        return state.holdsSlot();
    }

    /** Called only by state objects to move the booking to its next state. */
    public void setState(BookingState state) {
        this.state = Objects.requireNonNull(state);
    }

    public BookingState getState() { return state; }
    public String getStatus() { return state.name(); }
    public String getId() { return id; }
    public User getUser() { return user; }
    public Facility getFacility() { return facility; }
    public TimeSlot getSlot() { return slot; }
    public int getAttendees() { return attendees; }

    @Override
    public String toString() {
        return id + " [" + facility.getName() + ", " + slot + ", " + user.getName() + ", " + state.name() + "]";
    }
}
