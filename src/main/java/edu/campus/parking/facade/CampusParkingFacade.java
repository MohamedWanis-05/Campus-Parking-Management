package edu.campus.parking.facade;

import edu.campus.parking.command.CancelReservationCommand;
import edu.campus.parking.command.CheckInCommand;
import edu.campus.parking.command.CommandManager;
import edu.campus.parking.command.CompleteReservationCommand;
import edu.campus.parking.command.ReserveSpaceCommand;
import edu.campus.parking.event.AuditLogger;
import edu.campus.parking.event.DriverNotificationService;
import edu.campus.parking.event.OccupancyMonitor;
import edu.campus.parking.event.ParkingEventPublisher;
import edu.campus.parking.event.ParkingListener;
import edu.campus.parking.model.Driver;
import edu.campus.parking.model.DriverCategory;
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
import edu.campus.parking.service.ParkingService;

import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

/**
 * Facade pattern: <b>Facade</b>. The single, simple entry point used by the controllers (JavaFX
 * and console demo). It builds and wires the subsystem (repositories, policies, publisher and
 * observers, service, command manager) so the presentation layer never touches those classes.
 */
public final class CampusParkingFacade {
    private final ParkingService service;
    private final PolicyRegistry policies;
    private final ParkingEventPublisher publisher;
    private final CommandManager commands;
    private final DriverNotificationService notifications;
    private final AuditLogger auditLog;
    private final OccupancyMonitor occupancy;

    public CampusParkingFacade(Clock clock) {
        this.policies = PolicyRegistry.withDefaults();
        this.publisher = new ParkingEventPublisher();
        this.commands = new CommandManager();
        this.service = new ParkingService(new DriverRepository(), new SpaceRepository(), new ReservationRepository(),
                policies, publisher, clock);

        // Three independent observers of the same parking events.
        this.notifications = new DriverNotificationService();
        this.auditLog = new AuditLogger();
        this.occupancy = new OccupancyMonitor();
        publisher.subscribe(notifications);
        publisher.subscribe(auditLog);
        publisher.subscribe(occupancy);
    }

    public CampusParkingFacade() {
        this(Clock.systemDefaultZone());
    }

    // ---------------------------------------------------------------- drivers, vehicles, spaces
    public Driver registerDriver(String name, DriverCategory category, boolean accessibilityPermit) {
        return service.registerDriver(name, category, accessibilityPermit);
    }

    public Vehicle registerVehicle(String driverId, String plate, VehicleType type) {
        return service.registerVehicle(driverId, plate, type);
    }

    public List<Driver> getDrivers() { return service.getDrivers(); }

    public ParkingSpace addSpace(String id, String zone, SpaceCategory category, LocalTime opening, LocalTime closing) {
        return service.addSpace(id, zone, category, opening, closing);
    }

    public List<ParkingSpace> getSpaces() { return service.getSpaces(); }

    public List<String> getZones() { return service.getZones(); }

    public List<ParkingSpace> searchSpaces(String zone, SpaceCategory category) {
        return service.searchSpaces(zone, category);
    }

    public List<ParkingSpace> availableSpaces(LocalDate date, LocalTime start, LocalTime end) {
        return service.availableSpaces(new TimeSlot(date, start, end));
    }

    public List<TimeSlot> freeSlots(String spaceId, LocalDate date) { return service.freeSlots(spaceId, date); }

    public int quoteFee(String driverId, String spaceId, LocalDate date, LocalTime start, LocalTime end) {
        return service.quoteFee(driverId, spaceId, new TimeSlot(date, start, end));
    }

    public LocalDate today() { return service.today(); }

    // ---------------------------------------------------------------- reservations (via commands)
    public Reservation reserve(String driverId, String plate, String spaceId, LocalDate date,
                               LocalTime start, LocalTime end) {
        ReserveSpaceCommand command = new ReserveSpaceCommand(service,
                new ReservationRequest(driverId, plate, spaceId, new TimeSlot(date, start, end)));
        commands.execute(command);
        return command.getCreated();
    }

    public void cancel(String reservationId) { commands.execute(new CancelReservationCommand(service, reservationId)); }

    public void checkIn(String reservationId) { commands.execute(new CheckInCommand(service, reservationId)); }

    public void complete(String reservationId) {
        commands.execute(new CompleteReservationCommand(service, reservationId));
    }

    public String undoLast() { return commands.undo(); }

    public boolean canUndo() { return commands.canUndo(); }

    public List<String> commandHistory() { return commands.getHistory(); }

    public List<Reservation> getReservations() { return service.getReservations(); }

    public List<Reservation> getReservationsOf(String driverId) { return service.getReservationsOf(driverId); }

    // ---------------------------------------------------------------- policies (strategies)
    public List<ParkingPolicy> availablePolicies() { return policies.getAvailable(); }

    public ParkingPolicy policyFor(DriverCategory category) { return policies.policyFor(category); }

    public void assignPolicy(DriverCategory category, String policyName) { policies.assign(category, policyName); }

    // ---------------------------------------------------------------- observers' output
    public void addParkingListener(ParkingListener listener) { publisher.subscribe(listener); }

    public List<String> notificationsFor(String driverId) { return notifications.inboxOf(driverId); }

    public List<String> auditLog() { return auditLog.getEntries(); }

    public String occupancySummary() { return occupancy.summary(); }

    /** Capacity per zone for a period: free spaces / total spaces. */
    public String capacitySummary(LocalDate date, LocalTime start, LocalTime end) {
        List<ParkingSpace> free = availableSpaces(date, start, end);
        StringBuilder sb = new StringBuilder();
        for (String zone : getZones()) {
            long total = getSpaces().stream().filter(s -> s.getZone().equals(zone)).count();
            long open = free.stream().filter(s -> s.getZone().equals(zone)).count();
            sb.append(String.format("%-21s %d / %d free%n", zone, open, total));
        }
        return sb.toString();
    }
}
