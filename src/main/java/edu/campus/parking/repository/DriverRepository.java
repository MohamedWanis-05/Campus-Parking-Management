package edu.campus.parking.repository;

import edu.campus.parking.model.Driver;
import edu.campus.parking.model.Vehicle;

import java.util.Optional;

public final class DriverRepository extends InMemoryRepository<Driver> {
    public DriverRepository() {
        super(Driver::getId);
    }

    /** Finds the owner of a plate across all drivers (plates are unique campus-wide). */
    public Optional<Driver> findOwnerOf(String plate) {
        return findAll().stream().filter(d -> d.vehicle(plate).isPresent()).findFirst();
    }

    public Optional<Vehicle> findVehicle(String plate) {
        return findOwnerOf(plate).flatMap(d -> d.vehicle(plate));
    }
}
