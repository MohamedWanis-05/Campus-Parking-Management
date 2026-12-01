package edu.campus.parking.event;

/** Observer pattern: <b>Observer</b> interface. Implementations react to reservation changes independently. */
@FunctionalInterface
public interface ParkingListener {
    void onParkingEvent(ParkingEvent event);
}
