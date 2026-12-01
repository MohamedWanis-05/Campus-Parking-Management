package edu.campus.booking.repository;

import edu.campus.booking.model.Booking;

import java.util.List;
import java.util.stream.Collectors;

public final class BookingRepository extends InMemoryRepository<Booking> {
    public BookingRepository() {
        super(Booking::getId);
    }

    public List<Booking> findActiveByFacility(String facilityId) {
        return findAll().stream()
                .filter(Booking::isActive)
                .filter(b -> b.getFacility().getId().equals(facilityId))
                .collect(Collectors.toList());
    }

    public List<Booking> findByUser(String userId) {
        return findAll().stream()
                .filter(b -> b.getUser().getId().equals(userId))
                .collect(Collectors.toList());
    }

    public List<Booking> findActiveByUser(String userId) {
        return findByUser(userId).stream().filter(Booking::isActive).collect(Collectors.toList());
    }
}
