package edu.campus.booking.model;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * A bookable campus facility. A facility is open between {@code openingTime} and
 * {@code closingTime} every day and is divided into one-hour time slots.
 */
public final class Facility {
    private final String id;
    private final String name;
    private final FacilityType type;
    private final int capacity;
    private final LocalTime openingTime;
    private final LocalTime closingTime;

    public Facility(String id, String name, FacilityType type, int capacity,
                    LocalTime openingTime, LocalTime closingTime) {
        if (capacity <= 0) {
            throw new IllegalArgumentException("Capacity must be positive");
        }
        if (!closingTime.isAfter(openingTime)) {
            throw new IllegalArgumentException("Closing time must be after opening time");
        }
        this.id = Objects.requireNonNull(id);
        this.name = Objects.requireNonNull(name);
        this.type = Objects.requireNonNull(type);
        this.capacity = capacity;
        this.openingTime = openingTime;
        this.closingTime = closingTime;
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public FacilityType getType() { return type; }
    public int getCapacity() { return capacity; }
    public LocalTime getOpeningTime() { return openingTime; }
    public LocalTime getClosingTime() { return closingTime; }

    /** True if the whole slot lies inside the facility's opening hours. */
    public boolean isOpenDuring(TimeSlot slot) {
        return !slot.getStart().isBefore(openingTime) && !slot.getEnd().isAfter(closingTime);
    }

    /** All one-hour slots of the given day, regardless of bookings. */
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
        return id + " - " + name;
    }
}
