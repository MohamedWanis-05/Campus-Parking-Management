package edu.campus.booking.service;

import edu.campus.booking.event.BookingEvent;
import edu.campus.booking.event.BookingEventPublisher;
import edu.campus.booking.event.BookingEventType;
import edu.campus.booking.model.Booking;
import edu.campus.booking.model.BookingException;
import edu.campus.booking.model.BookingRequest;
import edu.campus.booking.model.Facility;
import edu.campus.booking.model.FacilityType;
import edu.campus.booking.model.TimeSlot;
import edu.campus.booking.model.User;
import edu.campus.booking.model.UserCategory;
import edu.campus.booking.policy.BookingPolicy;
import edu.campus.booking.policy.PolicyRegistry;
import edu.campus.booking.repository.BookingRepository;
import edu.campus.booking.repository.FacilityRepository;
import edu.campus.booking.repository.UserRepository;

import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Consumer;
import java.util.stream.Collectors;

/**
 * Core business logic of the booking system (part of the MVC <b>Model</b>).
 * <ul>
 *   <li>Strategy <b>Context</b>: delegates category-specific rules to the {@link BookingPolicy}
 *       currently assigned in the {@link PolicyRegistry}.</li>
 *   <li>Observer: publishes a {@link BookingEvent} for every change through the
 *       {@link BookingEventPublisher} (the Subject).</li>
 *   <li>State: lifecycle changes are delegated to {@link Booking}, which delegates to its state.</li>
 *   <li>Command <b>Receiver</b>: the booking commands call these methods.</li>
 * </ul>
 * Rules that apply to everybody (conflicts, capacity, opening hours, past slots) live here;
 * rules that vary by user group live in the policies.
 */
public class BookingService {
    private final UserRepository users;
    private final FacilityRepository facilities;
    private final BookingRepository bookings;
    private final PolicyRegistry policies;
    private final BookingEventPublisher publisher;
    private final Clock clock;
    private final AtomicInteger nextUserId = new AtomicInteger(1);
    private final AtomicInteger nextBookingId = new AtomicInteger(1001);

    public BookingService(UserRepository users, FacilityRepository facilities, BookingRepository bookings,
                          PolicyRegistry policies, BookingEventPublisher publisher, Clock clock) {
        this.users = Objects.requireNonNull(users);
        this.facilities = Objects.requireNonNull(facilities);
        this.bookings = Objects.requireNonNull(bookings);
        this.policies = Objects.requireNonNull(policies);
        this.publisher = Objects.requireNonNull(publisher);
        this.clock = Objects.requireNonNull(clock);
    }

    // ------------------------------------------------------------------ users & facilities

    public User registerUser(String name, UserCategory category) {
        String trimmed = name == null ? "" : name.trim();
        if (trimmed.isEmpty()) {
            throw new BookingException("User name must not be empty.");
        }
        boolean duplicate = users.findAll().stream().anyMatch(u -> u.getName().equalsIgnoreCase(trimmed));
        if (duplicate) {
            throw new BookingException("A user named '" + trimmed + "' is already registered.");
        }
        User user = new User(String.format("U%03d", nextUserId.getAndIncrement()), trimmed, category);
        users.save(user);
        return user;
    }

    public Facility addFacility(String id, String name, FacilityType type, int capacity,
                                LocalTime opening, LocalTime closing) {
        if (id == null || id.isBlank() || name == null || name.isBlank()) {
            throw new BookingException("Facility id and name are required.");
        }
        if (facilities.exists(id.trim())) {
            throw new BookingException("Facility " + id.trim() + " already exists.");
        }
        try {
            Facility facility = new Facility(id.trim(), name.trim(), type, capacity, opening, closing);
            facilities.save(facility);
            return facility;
        } catch (IllegalArgumentException e) {
            throw new BookingException(e.getMessage());
        }
    }

    public List<User> getUsers() { return users.findAll(); }

    public List<Facility> getFacilities() { return facilities.findAll(); }

    /** Search facilities by optional type and minimum capacity. */
    public List<Facility> searchFacilities(FacilityType type, int minCapacity) {
        return facilities.findAll().stream()
                .filter(f -> type == null || f.getType() == type)
                .filter(f -> f.getCapacity() >= minCapacity)
                .collect(Collectors.toList());
    }

    /** One-hour slots of the day that are neither booked nor already in the past. */
    public List<TimeSlot> freeSlots(String facilityId, LocalDate date) {
        Facility facility = facility(facilityId);
        List<Booking> active = bookings.findActiveByFacility(facilityId);
        LocalDateTime now = LocalDateTime.now(clock);
        return facility.dailySlots(date).stream()
                .filter(slot -> slot.startDateTime().isAfter(now) || slot.startDateTime().isEqual(now))
                .filter(slot -> active.stream().noneMatch(b -> b.getSlot().overlaps(slot)))
                .collect(Collectors.toList());
    }

    // ------------------------------------------------------------------ bookings

    public Booking createBooking(BookingRequest request) {
        User user = null;
        try {
            user = user(request.getUserId());
            Facility facility = facility(request.getFacilityId());
            TimeSlot slot = request.getSlot();
            validateCommonRules(user, facility, slot, request.getAttendees());

            BookingPolicy policy = policies.policyFor(user.getCategory());
            policy.validate(user, facility, slot, bookings.findActiveByUser(user.getId()), LocalDate.now(clock));

            Booking booking = new Booking("B" + nextBookingId.getAndIncrement(), user, facility, slot,
                    request.getAttendees());
            bookings.save(booking);
            publish(BookingEventType.CREATED, booking, "Booking " + booking.getId() + " created for "
                    + user.getName() + ": " + facility.getName() + " " + slot + ", " + booking.getAttendees()
                    + " attendee(s) [policy: " + policy.getName() + "]");
            return booking;
        } catch (BookingException e) {
            publisher.publish(new BookingEvent(BookingEventType.REJECTED, null, user,
                    e.getMessage(),
                    LocalDateTime.now(clock)));
            throw e;
        }
    }

    private void validateCommonRules(User user, Facility facility, TimeSlot slot, int attendees) {
        if (slot.getStart().getMinute() != 0 || slot.getEnd().getMinute() != 0) {
            throw new BookingException("Bookings must start and end on the hour.");
        }
        if (slot.startDateTime().isBefore(LocalDateTime.now(clock))) {
            throw new BookingException("Cannot book a time slot in the past (" + slot + ").");
        }
        if (!facility.isOpenDuring(slot)) {
            throw new BookingException(facility.getName() + " is only open " + facility.getOpeningHours() + ".");
        }
        if (attendees <= 0) {
            throw new BookingException("Number of attendees must be at least 1.");
        }
        if (attendees > facility.getCapacity()) {
            throw new BookingException("Excessive capacity: " + attendees + " attendees but "
                    + facility.getName() + " holds only " + facility.getCapacity() + ".");
        }
        for (Booking existing : bookings.findActiveByFacility(facility.getId())) {
            if (existing.getSlot().overlaps(slot)) {
                if (existing.getUser().getId().equals(user.getId())) {
                    throw new BookingException("Duplicate request: " + user.getName() + " already booked "
                            + facility.getName() + " at " + existing.getSlot() + " (" + existing.getId() + ").");
                }
                throw new BookingException("Time slot conflict: " + facility.getName() + " is already booked "
                        + existing.getSlot() + " (" + existing.getId() + ").");
            }
        }
        for (Booking own : bookings.findActiveByUser(user.getId())) {
            if (own.getSlot().overlaps(slot)) {
                throw new BookingException(user.getName() + " already has an overlapping booking "
                        + own.getId() + " at " + own.getFacility().getName() + ".");
            }
        }
    }

    public Booking checkIn(String bookingId) {
        return transition(bookingId, Booking::checkIn, BookingEventType.CHECKED_IN, "checked in");
    }

    public Booking complete(String bookingId) {
        return transition(bookingId, Booking::complete, BookingEventType.COMPLETED, "completed, slot released");
    }

    public Booking cancel(String bookingId) {
        return transition(bookingId, Booking::cancel, BookingEventType.CANCELLED, "cancelled, slot released");
    }

    /** Re-activates a cancelled booking (used by undo). The slot must still be free. */
    public Booking reinstate(String bookingId) {
        Booking booking = booking(bookingId);
        for (Booking other : bookings.findActiveByFacility(booking.getFacility().getId())) {
            if (other != booking && other.getSlot().overlaps(booking.getSlot())) {
                throw new BookingException("Cannot restore " + bookingId + ": slot was taken by " + other.getId() + ".");
            }
        }
        return transition(bookingId, Booking::reinstate, BookingEventType.REINSTATED, "reinstated");
    }

    private Booking transition(String bookingId, Consumer<Booking> action, BookingEventType type, String verb) {
        Booking booking = booking(bookingId);
        try {
            action.accept(booking); // the current State decides whether this is allowed
        } catch (BookingException e) {
            publisher.publish(new BookingEvent(BookingEventType.REJECTED, booking, booking.getUser(),
                    e.getMessage(), LocalDateTime.now(clock)));
            throw e;
        }
        publish(type, booking, "Booking " + booking.getId() + " (" + booking.getFacility().getName() + " "
                + booking.getSlot() + ", " + booking.getUser().getName() + ") " + verb);
        return booking;
    }

    public List<Booking> getBookings() { return bookings.findAll(); }

    public List<Booking> getBookingsOf(String userId) { return bookings.findByUser(userId); }

    public Booking booking(String bookingId) {
        return bookings.findById(bookingId)
                .orElseThrow(() -> new BookingException("No booking with id " + bookingId + "."));
    }

    public User user(String userId) {
        return users.findById(userId).orElseThrow(() -> new BookingException("Unknown user " + userId + "."));
    }

    public Facility facility(String facilityId) {
        return facilities.findById(facilityId)
                .orElseThrow(() -> new BookingException("Unknown facility " + facilityId + "."));
    }

    public LocalDate today() {
        return LocalDate.now(clock);
    }

    private void publish(BookingEventType type, Booking booking, String message) {
        publisher.publish(new BookingEvent(type, booking, booking.getUser(), message, LocalDateTime.now(clock)));
    }
}
