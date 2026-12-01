package edu.campus.parking.command;

import edu.campus.parking.service.ParkingService;

/** Concrete command: the vehicle arrived. Not undoable. */
public final class CheckInCommand implements ParkingCommand {
    private final ParkingService receiver;
    private final String reservationId;

    public CheckInCommand(ParkingService receiver, String reservationId) {
        this.receiver = receiver;
        this.reservationId = reservationId;
    }

    @Override
    public void execute() { receiver.checkIn(reservationId); }

    @Override
    public void undo() { throw new UnsupportedOperationException("Check-in cannot be undone"); }

    @Override
    public boolean isUndoable() { return false; }

    @Override
    public String describe() { return "Check in " + reservationId; }
}
