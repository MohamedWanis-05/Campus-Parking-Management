package edu.campus.booking.facade;

import edu.campus.booking.command.BookingCommand;
import edu.campus.booking.command.CancelBookingCommand;
import edu.campus.booking.command.CheckInBookingCommand;
import edu.campus.booking.command.CommandManager;
import edu.campus.booking.command.CompleteBookingCommand;
import edu.campus.booking.command.CreateBookingCommand;
import edu.campus.booking.event.AuditLogger;
import edu.campus.booking.event.BookingEventPublisher;
import edu.campus.booking.event.BookingListener;
import edu.campus.booking.event.OccupancyMonitor;
import edu.campus.booking.event.UserNotificationService;
import edu.campus.booking.model.Booking;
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
import edu.campus.booking.service.BookingService;

import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

/**
 * Facade pattern: <b>Facade</b>. One simple entry point for the controllers (GUI and console
 * demo). It wires the subsystem together (repositories, policies, event publisher and its
 * observers, booking service, command manager) and hides it from the presentation layer:
 * a controller never creates a command, a policy or a repository itself.
 */
public final class CampusBookingFacade {
    private final BookingService service;
    private final PolicyRegistry policies;
    private final BookingEventPublisher publisher;
    private final CommandManager commands;
    private final UserNotificationService notifications;
    private final AuditLogger auditLog;
    private final OccupancyMonitor occupancy;

    public CampusBookingFacade(Clock clock) {
        this.policies = PolicyRegistry.withDefaults();
        this.publisher = new BookingEventPublisher();
        this.commands = new CommandManager();
        this.service = new BookingService(new UserRepository(), new FacilityRepository(), new BookingRepository(),
                policies, publisher, clock);

        // Three independent observers of the same booking events.
        this.notifications = new UserNotificationService();
        this.auditLog = new AuditLogger();
        this.occupancy = new OccupancyMonitor();
        publisher.subscribe(notifications);
        publisher.subscribe(auditLog);
        publisher.subscribe(occupancy);
    }

    public CampusBookingFacade() {
        this(Clock.systemDefaultZone());
    }

    // ---------------------------------------------------------------- users & facilities
    public User registerUser(String name, UserCategory category) { return service.registerUser(name, category); }

    public List<User> getUsers() { return service.getUsers(); }

    public Facility addFacility(String id, String name, FacilityType type, int capacity,
                                LocalTime opening, LocalTime closing) {
        return service.addFacility(id, name, type, capacity, opening, closing);
    }

    public List<Facility> getFacilities() { return service.getFacilities(); }

    public List<Facility> searchFacilities(FacilityType type, int minCapacity) {
        return service.searchFacilities(type, minCapacity);
    }

    public List<TimeSlot> freeSlots(String facilityId, LocalDate date) { return service.freeSlots(facilityId, date); }

    public LocalDate today() { return service.today(); }

    // ---------------------------------------------------------------- bookings (via commands)
    public Booking book(String userId, String facilityId, LocalDate date, LocalTime start, LocalTime end,
                        int attendees) {
        CreateBookingCommand command = new CreateBookingCommand(service,
                new BookingRequest(userId, facilityId, new TimeSlot(date, start, end), attendees));
        commands.execute(command);
        return command.getCreated();
    }

    public void cancel(String bookingId) { run(new CancelBookingCommand(service, bookingId)); }

    public void checkIn(String bookingId) { run(new CheckInBookingCommand(service, bookingId)); }

    public void complete(String bookingId) { run(new CompleteBookingCommand(service, bookingId)); }

    public String undoLast() { return commands.undo(); }

    public boolean canUndo() { return commands.canUndo(); }

    public List<String> commandHistory() { return commands.getHistory(); }

    private void run(BookingCommand command) { commands.execute(command); }

    public List<Booking> getBookings() { return service.getBookings(); }

    public List<Booking> getBookingsOf(String userId) { return service.getBookingsOf(userId); }

    // ---------------------------------------------------------------- policies (strategies)
    public List<BookingPolicy> availablePolicies() { return policies.getAvailable(); }

    public BookingPolicy policyFor(UserCategory category) { return policies.policyFor(category); }

    public void assignPolicy(UserCategory category, String policyName) { policies.assign(category, policyName); }

    // ---------------------------------------------------------------- observers' output
    public void addBookingListener(BookingListener listener) { publisher.subscribe(listener); }

    public List<String> notificationsFor(String userId) { return notifications.inboxOf(userId); }

    public List<String> auditLog() { return auditLog.getEntries(); }

    public String occupancySummary() { return occupancy.summary(); }
}
