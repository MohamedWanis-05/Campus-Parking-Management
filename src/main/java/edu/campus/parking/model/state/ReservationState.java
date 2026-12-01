package edu.campus.parking.model.state;

import edu.campus.parking.model.Reservation;

/**
 * State pattern: <b>State</b> interface.
 * <pre>
 *            checkIn (vehicle arrives)     complete (vehicle leaves)
 *  CONFIRMED -----------------------> PARKED ------------------------> COMPLETED
 *      |  ^ \_________________________________________________________/^
 *      |  |                       complete
 *  cancel | reinstate (undo of a cancel)
 *      v  |
 *  CANCELLED
 * </pre>
 * Every transition not drawn above is rejected with a clear message.
 */
public interface ReservationState {
    void checkIn(Reservation reservation);
    void complete(Reservation reservation);
    void cancel(Reservation reservation);
    void reinstate(Reservation reservation);

    /** Whether a reservation in this state still occupies the space. */
    boolean holdsSpace();

    String name();
}
