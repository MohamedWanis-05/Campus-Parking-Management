package edu.campus.parking.command;

import edu.campus.parking.service.ParkingService;

/** Concrete command: the vehicle left, release the space. Not undoable (final state). */
public final class CompleteReservationCommand implements ParkingCommand {
    private final ParkingService receiver;
    private final String reservationId;

    public CompleteReservationCommand(ParkingService receiver, String reservationId) {
        this.receiver = receiver;
        this.reservationId = reservationId;
    }

    @Override
    public void execute() { receiver.complete(reservationId); }

    @Override
    public void undo() { throw new UnsupportedOperationException("Completion cannot be undone"); }

    @Override
    public boolean isUndoable() { return false; }

    @Override
    public String describe() { return "Complete " + reservationId; }
}
