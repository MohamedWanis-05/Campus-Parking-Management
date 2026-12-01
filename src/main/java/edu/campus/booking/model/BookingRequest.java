package edu.campus.booking.model;

import java.util.Objects;

/** Input data for creating a booking (a simple value object passed from the controller). */
public final class BookingRequest {
    private final String userId;
    private final String facilityId;
    private final TimeSlot slot;
    private final int attendees;

    public BookingRequest(String userId, String facilityId, TimeSlot slot, int attendees) {
        this.userId = Objects.requireNonNull(userId, "user");
        this.facilityId = Objects.requireNonNull(facilityId, "facility");
        this.slot = Objects.requireNonNull(slot, "slot");
        this.attendees = attendees;
    }

    public String getUserId() { return userId; }
    public String getFacilityId() { return facilityId; }
    public TimeSlot getSlot() { return slot; }
    public int getAttendees() { return attendees; }
}
