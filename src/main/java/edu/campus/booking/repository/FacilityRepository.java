package edu.campus.booking.repository;

import edu.campus.booking.model.Facility;

public final class FacilityRepository extends InMemoryRepository<Facility> {
    public FacilityRepository() {
        super(Facility::getId);
    }
}
