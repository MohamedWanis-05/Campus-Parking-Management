package edu.campus.parking.event;

import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Concrete observer #1: sends a (simulated) message to the affected driver's inbox. */
public final class DriverNotificationService implements ParkingListener {
    private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("HH:mm:ss");
    private final Map<String, List<String>> inboxes = new HashMap<>();

    @Override
    public void onParkingEvent(ParkingEvent event) {
        event.getDriver().ifPresent(driver -> inboxes.computeIfAbsent(driver.getId(), k -> new ArrayList<>())
                .add("[" + TIME.format(event.getTimestamp()) + "] Dear " + driver.getName() + ", " + describe(event)));
    }

    private String describe(ParkingEvent event) {
        String details = event.getReservation()
                .map(r -> " space " + r.getSpace().getId() + " for " + r.getVehicle().getPlate() + " on "
                        + r.getSlot() + " (" + r.getId() + ", fee " + r.getFee() + " EGP)")
                .orElse("");
        switch (event.getType()) {
            case RESERVED:   return "your reservation is confirmed:" + details;
            case CHECKED_IN: return "your vehicle checked in at" + details;
            case COMPLETED:  return "your reservation is completed, the space is released:" + details;
            case CANCELLED:  return "your reservation was cancelled:" + details;
            case REINSTATED: return "your reservation was restored:" + details;
            case REJECTED:   return "your request was rejected: " + event.getMessage();
            default:         return event.getMessage();
        }
    }

    public List<String> inboxOf(String driverId) {
        return Collections.unmodifiableList(inboxes.getOrDefault(driverId, List.of()));
    }
}
