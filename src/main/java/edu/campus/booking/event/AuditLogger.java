package edu.campus.booking.event;

import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Concrete observer #2: keeps a chronological audit trail of every booking event. */
public final class AuditLogger implements BookingListener {
    private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    private final List<String> entries = new ArrayList<>();

    @Override
    public void onBookingEvent(BookingEvent event) {
        entries.add(TIME.format(event.getTimestamp()) + "  " + String.format("%-10s", event.getType())
                + "  " + (event.getType() == BookingEventType.REJECTED
                        ? event.getUser().map(u -> "(" + u.getName() + ") ").orElse("") : "")
                + event.getMessage());
    }

    public List<String> getEntries() {
        return Collections.unmodifiableList(entries);
    }
}
