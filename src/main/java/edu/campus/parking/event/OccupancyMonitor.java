package edu.campus.parking.event;

import edu.campus.parking.model.Reservation;

import java.util.Map;
import java.util.TreeMap;

/**
 * Concrete observer #3: keeps, per zone, how many reservations currently hold a space, how many
 * hours are reserved and the fees of active and completed reservations. It is updated purely from
 * events and never queries the repositories.
 */
public final class OccupancyMonitor implements ParkingListener {
    private final Map<String, Integer> activeByZone = new TreeMap<>();
    private final Map<String, Long> hoursByZone = new TreeMap<>();
    private final Map<String, Integer> revenueByZone = new TreeMap<>();

    @Override
    public void onParkingEvent(ParkingEvent event) {
        event.getReservation().ifPresent(r -> {
            switch (event.getType()) {
                case RESERVED:
                case REINSTATED:
                    adjust(r, +1, +r.getFee());
                    break;
                case CANCELLED:
                    adjust(r, -1, -r.getFee());   // a cancelled reservation is not charged
                    break;
                case COMPLETED:
                    adjust(r, -1, 0);             // space released, fee is earned
                    break;
                default:
                    break;
            }
        });
    }

    private void adjust(Reservation r, int sign, int fee) {
        String zone = r.getSpace().getZone();
        activeByZone.merge(zone, sign, Integer::sum);
        hoursByZone.merge(zone, sign * r.getSlot().durationHours(), Long::sum);
        revenueByZone.merge(zone, fee, Integer::sum);
    }

    public int activeReservations(String zone) {
        return activeByZone.getOrDefault(zone, 0);
    }

    public String summary() {
        if (activeByZone.isEmpty()) {
            return "No reservations yet.";
        }
        StringBuilder sb = new StringBuilder();
        activeByZone.forEach((zone, active) -> sb.append(String.format(
                "%-21s %d active, %d h reserved, %d EGP%n",
                zone, active, hoursByZone.getOrDefault(zone, 0L), revenueByZone.getOrDefault(zone, 0))));
        return sb.toString();
    }
}
