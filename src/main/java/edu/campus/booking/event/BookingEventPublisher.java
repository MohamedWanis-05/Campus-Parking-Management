package edu.campus.booking.event;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Observer pattern: <b>Subject</b>. The booking service publishes events here; it does not
 * know who is listening (notifications, audit log, occupancy monitor, the JavaFX view...).
 */
public final class BookingEventPublisher {
    private final List<BookingListener> listeners = new CopyOnWriteArrayList<>();

    public void subscribe(BookingListener listener) {
        listeners.add(listener);
    }

    public void unsubscribe(BookingListener listener) {
        listeners.remove(listener);
    }

    public void publish(BookingEvent event) {
        for (BookingListener listener : listeners) {
            listener.onBookingEvent(event);
        }
    }

    public int listenerCount() {
        return listeners.size();
    }
}
