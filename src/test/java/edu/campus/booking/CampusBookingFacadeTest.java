package edu.campus.booking;

import edu.campus.booking.app.SampleData;
import edu.campus.booking.event.BookingEvent;
import edu.campus.booking.event.BookingEventType;
import edu.campus.booking.facade.CampusBookingFacade;
import edu.campus.booking.model.Booking;
import edu.campus.booking.model.BookingException;
import edu.campus.booking.model.TimeSlot;
import edu.campus.booking.model.UserCategory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** End-to-end tests through the facade, with a fixed clock (2026-12-01 09:00 UTC). */
class CampusBookingFacadeTest {
    private static final String MONA = "U001", OMAR = "U002", SARA = "U003";
    private final Clock clock = Clock.fixed(Instant.parse("2026-12-01T09:00:00Z"), ZoneOffset.UTC);
    private final LocalDate tomorrow = LocalDate.of(2026, 12, 2);
    private CampusBookingFacade facade;
    private final List<BookingEvent> events = new ArrayList<>();

    @BeforeEach
    void setUp() {
        facade = new CampusBookingFacade(clock);
        SampleData.load(facade);
        facade.addBookingListener(events::add);
    }

    private Booking book(String user, String facility, int from, int to, int people) {
        return facade.book(user, facility, tomorrow, LocalTime.of(from, 0), LocalTime.of(to, 0), people);
    }

    private static boolean hasStart(List<TimeSlot> slots, int hour) {
        return slots.stream().anyMatch(s -> s.getStart().equals(LocalTime.of(hour, 0)));
    }

    // ------------------------------------------------------------ core operations

    @Test
    void bookingTakesTheSlotAndCancellingReleasesIt() {
        Booking b = book(MONA, "SR-101", 10, 12, 3);
        assertEquals("CONFIRMED", b.getStatus());
        assertEquals(List.of(b), facade.getBookingsOf(MONA));
        assertFalse(hasStart(facade.freeSlots("SR-101", tomorrow), 10));
        assertFalse(hasStart(facade.freeSlots("SR-101", tomorrow), 11));

        facade.cancel(b.getId());
        assertEquals("CANCELLED", b.getStatus());
        assertTrue(hasStart(facade.freeSlots("SR-101", tomorrow), 10));
    }

    @Test
    void rejectsOverlappingBooking() {
        book(MONA, "SR-101", 10, 12, 3);
        BookingException e = assertThrows(BookingException.class, () -> book(OMAR, "SR-101", 11, 12, 2));
        assertTrue(e.getMessage().contains("conflict"));
    }

    @Test
    void rejectsExcessiveCapacityOutsideHoursAndPastSlots() {
        assertThrows(BookingException.class, () -> book(MONA, "SR-102", 10, 11, 5));   // capacity 4
        assertThrows(BookingException.class, () -> book(SARA, "LAB-301", 7, 8, 1));    // opens at 9
        assertThrows(BookingException.class, () -> facade.book(MONA, "SR-101", LocalDate.of(2026, 12, 1),
                LocalTime.of(8, 0), LocalTime.of(9, 0), 1));                            // in the past
    }

    @Test
    void rejectsDuplicateUserAndFacility() {
        assertThrows(BookingException.class, () -> facade.registerUser("mona ahmed", UserCategory.STUDENT));
        assertThrows(BookingException.class, () -> facade.addFacility("SR-101", "Dup", null, 3,
                LocalTime.of(8, 0), LocalTime.of(9, 0)));
    }

    // ------------------------------------------------------------ Strategy

    @Test
    void studentAndStaffPoliciesDiffer() {
        assertThrows(BookingException.class, () -> book(OMAR, "MR-201", 10, 11, 2)); // students: no meeting rooms
        assertThrows(BookingException.class, () -> book(OMAR, "SR-102", 10, 13, 2)); // students: max 2 h
        Booking staff = book(SARA, "MR-201", 10, 13, 8);                             // staff: 3 h meeting room OK
        assertEquals("CONFIRMED", staff.getStatus());
    }

    @Test
    void policyCanBeSwappedAtRuntime() {
        assertThrows(BookingException.class, () -> book(OMAR, "SR-102", 10, 13, 2));
        facade.assignPolicy(UserCategory.STUDENT, "Exam period");
        book(OMAR, "SR-102", 10, 13, 2);                                              // 3 h now allowed
        assertThrows(BookingException.class, () -> book(OMAR, "SR-101", 14, 15, 1)); // only 1 active
    }

    @Test
    void studentActiveBookingLimit() {
        book(MONA, "SR-101", 8, 9, 1);
        book(MONA, "SR-101", 9, 10, 1);
        BookingException e = assertThrows(BookingException.class, () -> book(MONA, "SR-101", 10, 11, 1));
        assertTrue(e.getMessage().contains("active bookings"));
    }

    // ------------------------------------------------------------ State

    @Test
    void stateTransitionsAreEnforced() {
        Booking b = book(SARA, "MR-201", 10, 11, 4);
        facade.checkIn(b.getId());
        assertEquals("CHECKED_IN", b.getStatus());
        assertThrows(BookingException.class, () -> facade.cancel(b.getId()));
        facade.complete(b.getId());
        assertEquals("COMPLETED", b.getStatus());
        assertFalse(b.isActive());
        assertThrows(BookingException.class, () -> facade.complete(b.getId()));
        assertThrows(BookingException.class, () -> facade.checkIn(b.getId()));
        assertTrue(hasStart(facade.freeSlots("MR-201", tomorrow), 10));
    }

    // ------------------------------------------------------------ Observer

    @Test
    void allObserversReactToBookingEvents() {
        Booking b = book(MONA, "SR-101", 10, 12, 3);
        facade.cancel(b.getId());
        assertThrows(BookingException.class, () -> book(MONA, "SR-102", 10, 11, 9));

        assertEquals(List.of(BookingEventType.CREATED, BookingEventType.CANCELLED, BookingEventType.REJECTED),
                events.stream().map(BookingEvent::getType).toList());
        assertEquals(3, facade.notificationsFor(MONA).size());
        assertEquals(3, facade.auditLog().size());
        assertTrue(facade.occupancySummary().contains("0 h booked"));
    }

    // ------------------------------------------------------------ Command

    @Test
    void undoCancelReinstatesAndUndoCreateCancels() {
        Booking b = book(MONA, "SR-101", 10, 12, 3);
        facade.cancel(b.getId());
        facade.undoLast();
        assertEquals("CONFIRMED", b.getStatus());
        facade.undoLast();
        assertEquals("CANCELLED", b.getStatus());
        assertFalse(facade.canUndo());
        assertThrows(BookingException.class, facade::undoLast);
        assertEquals(4, facade.commandHistory().size());
    }

    @Test
    void nonUndoableCommandClearsUndoStack() {
        Booking b = book(SARA, "MR-201", 10, 11, 4);
        assertTrue(facade.canUndo());
        facade.checkIn(b.getId());
        assertFalse(facade.canUndo());
        assertEquals("CHECKED_IN", b.getStatus());
    }

    @Test
    void failedCommandIsNotRecorded() {
        assertThrows(BookingException.class, () -> book(OMAR, "MR-201", 10, 11, 2));
        assertTrue(facade.commandHistory().isEmpty());
        assertFalse(facade.canUndo());
    }
}
