package edu.campus.booking.event;

import edu.campus.booking.model.Booking;

import java.util.Collections;
import java.util.Map;
import java.util.TreeMap;

/**
 * Concrete observer #3: maintains how many hours each facility is currently booked for.
 * It updates its own summary purely from events, without querying the booking repository.
 */
public final class OccupancyMonitor implements BookingListener {
    private final Map<String, Long> bookedHours = new TreeMap<>();
    private final Map<String, Integer> activeBookings = new TreeMap<>();

    @Override
    public void onBookingEvent(BookingEvent event) {
        event.getBooking().ifPresent(booking -> {
            switch (event.getType()) {
                case CREATED:
                case REINSTATED:
                    adjust(booking, +1);
                    break;
                case CANCELLED:
                case COMPLETED:
                    adjust(booking, -1);
                    break;
                default:
                    break; // check-in does not change occupancy
            }
        });
    }

    private void adjust(Booking booking, int sign) {
        String key = booking.getFacility().getId() + " " + booking.getFacility().getName();
        bookedHours.merge(key, sign * booking.getSlot().durationHours(), Long::sum);
        activeBookings.merge(key, sign, Integer::sum);
    }

    public Map<String, Long> getBookedHours() {
        return Collections.unmodifiableMap(bookedHours);
    }

    public String summary() {
        if (bookedHours.isEmpty()) {
            return "No active bookings.";
        }
        StringBuilder sb = new StringBuilder();
        bookedHours.forEach((facility, hours) -> sb.append(String.format("%-28s %2d active booking(s), %2d h booked%n",
                facility, activeBookings.getOrDefault(facility, 0), hours)));
        return sb.toString();
    }
}
