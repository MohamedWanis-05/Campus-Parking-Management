package edu.campus.parking.model;

import java.util.Objects;

/** Input data for a reservation (value object passed from the controller to the model). */
public final class ReservationRequest {
    private final String driverId;
    private final String plate;
    private final String spaceId;
    private final TimeSlot slot;

    public ReservationRequest(String driverId, String plate, String spaceId, TimeSlot slot) {
        this.driverId = Objects.requireNonNull(driverId, "driver");
        this.plate = Objects.requireNonNull(plate, "vehicle");
        this.spaceId = Objects.requireNonNull(spaceId, "space");
        this.slot = Objects.requireNonNull(slot, "period");
    }

    public String getDriverId() { return driverId; }
    public String getPlate() { return plate; }
    public String getSpaceId() { return spaceId; }
    public TimeSlot getSlot() { return slot; }
}
