package edu.campus.parking.repository;

import edu.campus.parking.model.Reservation;

import java.util.List;
import java.util.stream.Collectors;

public final class ReservationRepository extends InMemoryRepository<Reservation> {
    public ReservationRepository() {
        super(Reservation::getId);
    }

    public List<Reservation> findActiveBySpace(String spaceId) {
        return findAll().stream().filter(Reservation::isActive)
                .filter(r -> r.getSpace().getId().equals(spaceId)).collect(Collectors.toList());
    }

    public List<Reservation> findByDriver(String driverId) {
        return findAll().stream().filter(r -> r.getDriver().getId().equals(driverId)).collect(Collectors.toList());
    }

    public List<Reservation> findActiveByDriver(String driverId) {
        return findByDriver(driverId).stream().filter(Reservation::isActive).collect(Collectors.toList());
    }

    public List<Reservation> findActiveByVehicle(String plate) {
        return findAll().stream().filter(Reservation::isActive)
                .filter(r -> r.getVehicle().getPlate().equalsIgnoreCase(plate)).collect(Collectors.toList());
    }
}
