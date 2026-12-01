package edu.campus.parking.event;

import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Concrete observer #2: chronological audit trail of every parking event, including rejections. */
public final class AuditLogger implements ParkingListener {
    private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    private final List<String> entries = new ArrayList<>();

    @Override
    public void onParkingEvent(ParkingEvent event) {
        String who = event.getType() == ParkingEventType.REJECTED
                ? event.getDriver().map(d -> "(" + d.getName() + ") ").orElse("") : "";
        entries.add(TIME.format(event.getTimestamp()) + "  " + String.format("%-10s", event.getType())
                + "  " + who + event.getMessage());
    }

    public List<String> getEntries() {
        return Collections.unmodifiableList(entries);
    }
}
