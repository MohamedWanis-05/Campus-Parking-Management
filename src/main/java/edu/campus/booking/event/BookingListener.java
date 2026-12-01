package edu.campus.booking.event;

/** Observer pattern: <b>Observer</b> interface. Implementations react to booking changes independently. */
@FunctionalInterface
public interface BookingListener {
    void onBookingEvent(BookingEvent event);
}
