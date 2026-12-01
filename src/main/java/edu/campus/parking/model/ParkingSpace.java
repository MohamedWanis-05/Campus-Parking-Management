package edu.campus.parking.model;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * A parking space in a campus zone. It can be reserved between {@code openingTime} and
 * {@code closingTime} each day, in one-hour slots.
 */
public final class ParkingSpace {
    private final String id;
    private final String zone;
    private final SpaceCategory category;
    private final LocalTime openingTime;
    private final LocalTime closingTime;

    public ParkingSpace(String id, String zone, SpaceCategory category, LocalTime openingTime, LocalTime closingTime) {
        if (!closingTime.isAfter(openingTime)) {
            throw new IllegalArgumentException("Closing time must be after opening time");
        }
        this.id = Objects.requireNonNull(id);
        this.zone = Objects.requireNonNull(zone);
        this.category = Objects.requireNonNull(category);
        this.openingTime = openingTime;
        this.closingTime = closingTime;
    }

    public String getId() { return id; }
    public String getZone() { return zone; }
    public SpaceCategory getCategory() { return category; }
    public LocalTime getOpeningTime() { return openingTime; }
    public LocalTime getClosingTime() { return closingTime; }

    public boolean isOpenDuring(TimeSlot slot) {
        return !slot.getStart().isBefore(openingTime) && !slot.getEnd().isAfter(closingTime);
    }

    /** All one-hour slots of the day, regardless of reservations. */
    public List<TimeSlot> dailySlots(LocalDate date) {
        List<TimeSlot> slots = new ArrayList<>();
        for (LocalTime t = openingTime; t.plusHours(1).compareTo(closingTime) <= 0; t = t.plusHours(1)) {
            slots.add(new TimeSlot(date, t, t.plusHours(1)));
        }
        return slots;
    }

    public String getOpeningHours() {
        return openingTime + " - " + closingTime;
    }

    @Override
    public String toString() {
        return id + " (" + category + ", " + zone + ")";
    }
}
