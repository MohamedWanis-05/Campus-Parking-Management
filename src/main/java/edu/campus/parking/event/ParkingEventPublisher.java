package edu.campus.parking.event;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Observer pattern: <b>Subject</b>. The parking service publishes events here without knowing
 * who listens (driver notifications, audit log, occupancy monitor, the JavaFX controller).
 */
public final class ParkingEventPublisher {
    private final List<ParkingListener> listeners = new CopyOnWriteArrayList<>();

    public void subscribe(ParkingListener listener) {
        listeners.add(listener);
    }

    public void unsubscribe(ParkingListener listener) {
        listeners.remove(listener);
    }

    public void publish(ParkingEvent event) {
        for (ParkingListener listener : listeners) {
            listener.onParkingEvent(event);
        }
    }

    public int listenerCount() {
        return listeners.size();
    }
}
