package edu.campus.booking.event;

import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Concrete observer #1: sends a (simulated) confirmation message to the affected user.
 * Messages are kept in a per-user inbox that the UI displays.
 */
public final class UserNotificationService implements BookingListener {
    private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("HH:mm:ss");
    private final Map<String, List<String>> inboxes = new HashMap<>();

    @Override
    public void onBookingEvent(BookingEvent event) {
        event.getUser().ifPresent(user -> {
            String text = "[" + TIME.format(event.getTimestamp()) + "] Dear " + user.getName() + ", " + describe(event);
            inboxes.computeIfAbsent(user.getId(), k -> new ArrayList<>()).add(text);
        });
    }

    private String describe(BookingEvent event) {
        String details = event.getBooking()
                .map(b -> " " + b.getFacility().getName() + " on " + b.getSlot() + " (" + b.getId() + ")")
                .orElse("");
        switch (event.getType()) {
            case CREATED:    return "your booking is confirmed:" + details;
            case CHECKED_IN: return "you checked in to" + details;
            case COMPLETED:  return "your booking is completed, thank you:" + details;
            case CANCELLED:  return "your booking was cancelled:" + details;
            case REINSTATED: return "your booking was restored:" + details;
            case REJECTED:   return "your request was rejected: " + event.getMessage();
            default:         return event.getMessage();
        }
    }

    public List<String> inboxOf(String userId) {
        return Collections.unmodifiableList(inboxes.getOrDefault(userId, List.of()));
    }
}
