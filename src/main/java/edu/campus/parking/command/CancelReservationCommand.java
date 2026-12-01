package edu.campus.parking.command;

import edu.campus.parking.service.ParkingService;

/** Concrete command: cancel a reservation. Undo reinstates it if the space is still free. */
public final class CancelReservationCommand implements ParkingCommand {
    private final ParkingService receiver;
    private final String reservationId;

    public CancelReservationCommand(ParkingService receiver, String reservationId) {
        this.receiver = receiver;
        this.reservationId = reservationId;
    }

    @Override
    public void execute() { receiver.cancel(reservationId); }

    @Override
    public void undo() { receiver.reinstate(reservationId); }

    @Override
    public String describe() { return "Cancel " + reservationId; }
}
