package edu.campus.parking.repository;

import edu.campus.parking.model.ParkingSpace;

public final class SpaceRepository extends InMemoryRepository<ParkingSpace> {
    public SpaceRepository() {
        super(ParkingSpace::getId);
    }
}
