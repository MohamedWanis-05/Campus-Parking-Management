package edu.campus.parking.command;

import edu.campus.parking.model.Reservation;
import edu.campus.parking.model.ReservationRequest;
import edu.campus.parking.service.ParkingService;

/** Concrete command: reserve a space. Undo cancels the reservation that was created. */
public final class ReserveSpaceCommand implements ParkingCommand {
    private final ParkingService receiver;
    private final ReservationRequest request;
    private Reservation created;

    public ReserveSpaceCommand(ParkingService receiver, ReservationRequest request) {
        this.receiver = receiver;
        this.request = request;
    }

    @Override
    public void execute() { created = receiver.reserve(request); }

    @Override
    public void undo() { receiver.cancel(created.getId()); }

    public Reservation getCreated() { return created; }

    @Override
    public String describe() {
        return created == null ? "Reserve (not executed)"
                : "Reserve " + created.getId() + " (space " + created.getSpace().getId() + " " + created.getSlot() + ")";
    }
}
