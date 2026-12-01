package edu.campus.parking.service;

import edu.campus.parking.event.ParkingEvent;
import edu.campus.parking.event.ParkingEventPublisher;
import edu.campus.parking.event.ParkingEventType;
import edu.campus.parking.model.Driver;
import edu.campus.parking.model.DriverCategory;
import edu.campus.parking.model.ParkingException;
import edu.campus.parking.model.ParkingSpace;
import edu.campus.parking.model.Reservation;
import edu.campus.parking.model.ReservationRequest;
import edu.campus.parking.model.SpaceCategory;
import edu.campus.parking.model.TimeSlot;
import edu.campus.parking.model.Vehicle;
import edu.campus.parking.model.VehicleType;
import edu.campus.parking.policy.ParkingPolicy;
import edu.campus.parking.policy.PolicyRegistry;
import edu.campus.parking.repository.DriverRepository;
import edu.campus.parking.repository.ReservationRepository;
import edu.campus.parking.repository.SpaceRepository;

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
 * Core business logic (part of the MVC <b>Model</b>).
 * <ul>
 *   <li>Strategy <b>Context</b>: allocation and fee rules come from the {@link ParkingPolicy}
 *       currently assigned to the driver's category in the {@link PolicyRegistry}.</li>
 *   <li>Observer: every change (and every rejected request) is published through the
 *       {@link ParkingEventPublisher} (the Subject).</li>
 *   <li>State: lifecycle changes are delegated to {@link Reservation} and its state object.</li>
 *   <li>Command <b>Receiver</b>: the reservation commands call these methods.</li>
 * </ul>
 * Rules for everybody (overlaps, vehicle/space category, accessibility permit, opening hours,
 * past periods) live here; rules that differ by driver group live in the policies.
 */
public class ParkingService {
    private final DriverRepository drivers;
    private final SpaceRepository spaces;
    private final ReservationRepository reservations;
    private final PolicyRegistry policies;
    private final ParkingEventPublisher publisher;
    private final Clock clock;
    private final AtomicInteger nextDriverId = new AtomicInteger(1);
    private final AtomicInteger nextReservationId = new AtomicInteger(1001);

    public ParkingService(DriverRepository drivers, SpaceRepository spaces, ReservationRepository reservations,
                          PolicyRegistry policies, ParkingEventPublisher publisher, Clock clock) {
        this.drivers = Objects.requireNonNull(drivers);
        this.spaces = Objects.requireNonNull(spaces);
        this.reservations = Objects.requireNonNull(reservations);
        this.policies = Objects.requireNonNull(policies);
        this.publisher = Objects.requireNonNull(publisher);
        this.clock = Objects.requireNonNull(clock);
    }

    // ------------------------------------------------------------------ drivers, vehicles, spaces

    public Driver registerDriver(String name, DriverCategory category, boolean accessibilityPermit) {
        String trimmed = name == null ? "" : name.trim();
        if (trimmed.isEmpty()) {
            throw new ParkingException("Driver name must not be empty.");
        }
        if (category == null) {
            throw new ParkingException("Choose a driver category.");
        }
        if (drivers.findAll().stream().anyMatch(d -> d.getName().equalsIgnoreCase(trimmed))) {
            throw new ParkingException("A driver named '" + trimmed + "' is already registered.");
        }
        Driver driver = new Driver(String.format("D%03d", nextDriverId.getAndIncrement()), trimmed, category,
                accessibilityPermit);
        drivers.save(driver);
        return driver;
    }

    public Vehicle registerVehicle(String driverId, String plate, VehicleType type) {
        Driver driver = driver(driverId);
        String normalized = plate == null ? "" : plate.trim().toUpperCase();
        if (normalized.isEmpty()) {
            throw new ParkingException("Plate number must not be empty.");
        }
        if (type == null) {
            throw new ParkingException("Choose a vehicle type.");
        }
        drivers.findOwnerOf(normalized).ifPresent(owner -> {
            throw new ParkingException("Plate " + normalized + " is already registered to " + owner.getName() + ".");
        });
        Vehicle vehicle = new Vehicle(normalized, type);
        driver.addVehicle(vehicle);
        return vehicle;
    }

    public ParkingSpace addSpace(String id, String zone, SpaceCategory category, LocalTime opening, LocalTime closing) {
        if (id == null || id.isBlank() || zone == null || zone.isBlank() || category == null) {
            throw new ParkingException("Space id, zone and category are required.");
        }
        String key = id.trim().toUpperCase();
        if (spaces.exists(key)) {
            throw new ParkingException("Space " + key + " already exists.");
        }
        try {
            ParkingSpace space = new ParkingSpace(key, zone.trim(), category, opening, closing);
            spaces.save(space);
            return space;
        } catch (IllegalArgumentException | NullPointerException e) {
            throw new ParkingException("Invalid opening hours for space " + key + ".");
        }
    }

    public List<Driver> getDrivers() { return drivers.findAll(); }

    public List<ParkingSpace> getSpaces() { return spaces.findAll(); }

    public List<String> getZones() {
        return spaces.findAll().stream().map(ParkingSpace::getZone).distinct().sorted().collect(Collectors.toList());
    }

    /** Search spaces by optional zone and category. */
    public List<ParkingSpace> searchSpaces(String zone, SpaceCategory category) {
        return spaces.findAll().stream()
                .filter(s -> zone == null || s.getZone().equals(zone))
                .filter(s -> category == null || s.getCategory() == category)
                .collect(Collectors.toList());
    }

    /** Spaces that are open and not reserved during the whole period. */
    public List<ParkingSpace> availableSpaces(TimeSlot period) {
        return spaces.findAll().stream()
                .filter(s -> s.isOpenDuring(period))
                .filter(s -> reservations.findActiveBySpace(s.getId()).stream()
                        .noneMatch(r -> r.getSlot().overlaps(period)))
                .collect(Collectors.toList());
    }

    /** One-hour slots of a day that are not reserved and not in the past. */
    public List<TimeSlot> freeSlots(String spaceId, LocalDate date) {
        ParkingSpace space = space(spaceId);
        List<Reservation> active = reservations.findActiveBySpace(spaceId);
        LocalDateTime now = LocalDateTime.now(clock);
        return space.dailySlots(date).stream()
                .filter(slot -> !slot.startDateTime().isBefore(now))
                .filter(slot -> active.stream().noneMatch(r -> r.getSlot().overlaps(slot)))
                .collect(Collectors.toList());
    }

    /** Fee the driver's current policy would charge (no reservation is made). */
    public int quoteFee(String driverId, String spaceId, TimeSlot slot) {
        return policies.policyFor(driver(driverId).getCategory()).calculateFee(space(spaceId), slot);
    }

    // ------------------------------------------------------------------ reservations

    public Reservation reserve(ReservationRequest request) {
        Driver driver = null;
        try {
            driver = driver(request.getDriverId());
            Vehicle vehicle = driver.vehicle(request.getPlate()).orElseThrow(() -> new ParkingException(
                    "Vehicle " + request.getPlate() + " is not registered to this driver."));
            ParkingSpace space = space(request.getSpaceId());
            TimeSlot slot = request.getSlot();
            validateCommonRules(driver, vehicle, space, slot);

            ParkingPolicy policy = policies.policyFor(driver.getCategory());
            policy.validate(driver, vehicle, space, slot, reservations.findActiveByDriver(driver.getId()),
                    LocalDate.now(clock));
            int fee = policy.calculateFee(space, slot);

            Reservation reservation = new Reservation("R" + nextReservationId.getAndIncrement(), driver, vehicle,
                    space, slot, fee, policy.getName());
            reservations.save(reservation);
            publish(ParkingEventType.RESERVED, reservation, "Reservation " + reservation.getId() + ": space "
                    + space.getId() + " (" + space.getCategory() + ", " + space.getZone() + ") " + slot + " for "
                    + vehicle.getPlate() + " / " + driver.getName() + ", fee " + fee + " EGP [policy: "
                    + policy.getName() + "]");
            return reservation;
        } catch (ParkingException e) {
            publisher.publish(new ParkingEvent(ParkingEventType.REJECTED, null, driver, e.getMessage(),
                    LocalDateTime.now(clock)));
            throw e;
        }
    }

    private void validateCommonRules(Driver driver, Vehicle vehicle, ParkingSpace space, TimeSlot slot) {
        if (slot.getStart().getMinute() != 0 || slot.getEnd().getMinute() != 0) {
            throw new ParkingException("Reservations must start and end on the hour.");
        }
        if (slot.startDateTime().isBefore(LocalDateTime.now(clock))) {
            throw new ParkingException("Cannot reserve a period in the past (" + slot + ").");
        }
        if (!space.isOpenDuring(slot)) {
            throw new ParkingException("Space " + space.getId() + " can only be reserved " + space.getOpeningHours() + ".");
        }
        if (!space.getCategory().accepts(vehicle.getType())) {
            throw new ParkingException("Category rule: a " + vehicle.getType().toString().toLowerCase()
                    + " cannot use " + space.getCategory() + " space " + space.getId() + ".");
        }
        if (space.getCategory() == SpaceCategory.ACCESSIBLE && !driver.hasAccessibilityPermit()) {
            throw new ParkingException("Category rule: accessible space " + space.getId()
                    + " requires an accessibility permit.");
        }
        for (Reservation existing : reservations.findActiveBySpace(space.getId())) {
            if (existing.getSlot().overlaps(slot)) {
                if (existing.getDriver().getId().equals(driver.getId())) {
                    throw new ParkingException("Duplicate request: " + driver.getName() + " already reserved space "
                            + space.getId() + " at " + existing.getSlot() + " (" + existing.getId() + ").");
                }
                throw new ParkingException("Overlapping reservation: space " + space.getId() + " is already reserved "
                        + existing.getSlot() + " (" + existing.getId() + ").");
            }
        }
        for (Reservation own : reservations.findActiveByVehicle(vehicle.getPlate())) {
            if (own.getSlot().overlaps(slot)) {
                throw new ParkingException("Vehicle " + vehicle.getPlate() + " already has reservation " + own.getId()
                        + " in space " + own.getSpace().getId() + " for an overlapping period.");
            }
        }
    }

    public Reservation checkIn(String id) {
        return transition(id, Reservation::checkIn, ParkingEventType.CHECKED_IN, "vehicle checked in");
    }

    public Reservation complete(String id) {
        return transition(id, Reservation::complete, ParkingEventType.COMPLETED, "completed, space released");
    }

    public Reservation cancel(String id) {
        return transition(id, Reservation::cancel, ParkingEventType.CANCELLED, "cancelled, space released");
    }

    /** Re-activates a cancelled reservation (used by undo). The space must still be free. */
    public Reservation reinstate(String id) {
        Reservation reservation = reservation(id);
        for (Reservation other : reservations.findActiveBySpace(reservation.getSpace().getId())) {
            if (other != reservation && other.getSlot().overlaps(reservation.getSlot())) {
                throw new ParkingException("Cannot restore " + id + ": the space was taken by " + other.getId() + ".");
            }
        }
        return transition(id, Reservation::reinstate, ParkingEventType.REINSTATED, "reinstated");
    }

    private Reservation transition(String id, Consumer<Reservation> action, ParkingEventType type, String verb) {
        Reservation r = reservation(id);
        try {
            action.accept(r); // the current State decides whether this is allowed
        } catch (ParkingException e) {
            publisher.publish(new ParkingEvent(ParkingEventType.REJECTED, r, r.getDriver(), e.getMessage(),
                    LocalDateTime.now(clock)));
            throw e;
        }
        publish(type, r, "Reservation " + r.getId() + " (space " + r.getSpace().getId() + ", " + r.getSlot() + ", "
                + r.getVehicle().getPlate() + ") " + verb);
        return r;
    }

    public List<Reservation> getReservations() { return reservations.findAll(); }

    public List<Reservation> getReservationsOf(String driverId) { return reservations.findByDriver(driverId); }

    public Reservation reservation(String id) {
        return reservations.findById(id).orElseThrow(() -> new ParkingException("No reservation with id " + id + "."));
    }

    public Driver driver(String id) {
        return drivers.findById(id).orElseThrow(() -> new ParkingException("Unknown driver " + id + "."));
    }

    public ParkingSpace space(String id) {
        return spaces.findById(id).orElseThrow(() -> new ParkingException("Unknown parking space " + id + "."));
    }

    public LocalDate today() {
        return LocalDate.now(clock);
    }

    private void publish(ParkingEventType type, Reservation r, String message) {
        publisher.publish(new ParkingEvent(type, r, r.getDriver(), message, LocalDateTime.now(clock)));
    }
}
