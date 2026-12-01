package edu.campus.parking;

import edu.campus.parking.app.SampleData;
import edu.campus.parking.event.ParkingEvent;
import edu.campus.parking.event.ParkingEventType;
import edu.campus.parking.facade.CampusParkingFacade;
import edu.campus.parking.model.DriverCategory;
import edu.campus.parking.model.ParkingException;
import edu.campus.parking.model.Reservation;
import edu.campus.parking.model.TimeSlot;
import edu.campus.parking.model.VehicleType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** End-to-end tests through the facade with a fixed clock (2026-12-01 09:00 UTC). */
class CampusParkingFacadeTest {
    private static final String MONA = "D001", OMAR = "D002", SARA = "D003", YOUSSEF = "D004";
    private final Clock clock = Clock.fixed(Instant.parse("2026-12-01T09:00:00Z"), ZoneOffset.UTC);
    private final LocalDate tomorrow = LocalDate.of(2026, 12, 2);
    private final List<ParkingEvent> events = new ArrayList<>();
    private CampusParkingFacade facade;

    @BeforeEach
    void setUp() {
        facade = new CampusParkingFacade(clock);
        SampleData.load(facade);
        facade.addParkingListener(events::add);
    }

    private Reservation reserve(String driver, String plate, String space, int from, int to) {
        return facade.reserve(driver, plate, space, tomorrow, LocalTime.of(from, 0), LocalTime.of(to, 0));
    }

    private boolean free(String space, int hour) {
        return facade.freeSlots(space, tomorrow).stream().map(TimeSlot::getStart)
                .anyMatch(t -> t.equals(LocalTime.of(hour, 0)));
    }

    // ------------------------------------------------------------ core operations

    @Test
    void reservingTakesTheSpaceAndCancellingReleasesIt() {
        Reservation r = reserve(MONA, "ABC-123", "A-01", 9, 11);
        assertEquals("CONFIRMED", r.getStatus());
        assertEquals(List.of(r), facade.getReservationsOf(MONA));
        assertFalse(free("A-01", 9));
        assertFalse(facade.availableSpaces(tomorrow, LocalTime.of(10, 0), LocalTime.of(11, 0))
                .stream().anyMatch(s -> s.getId().equals("A-01")));

        facade.cancel(r.getId());
        assertEquals("CANCELLED", r.getStatus());
        assertTrue(free("A-01", 9));
        assertTrue(facade.availableSpaces(tomorrow, LocalTime.of(10, 0), LocalTime.of(11, 0))
                .stream().anyMatch(s -> s.getId().equals("A-01")));
    }

    @Test
    void rejectsOverlappingReservationForSameSpace() {
        reserve(MONA, "ABC-123", "A-01", 9, 12);
        ParkingException e = assertThrows(ParkingException.class, () -> reserve(YOUSSEF, "VIS-321", "A-01", 11, 12));
        assertTrue(e.getMessage().startsWith("Overlapping reservation"));
    }

    @Test
    void sameVehicleCannotBeInTwoSpacesAtOnce() {
        facade.registerVehicle(SARA, "STF-1", VehicleType.CAR);
        reserve(SARA, "STF-1", "S-01", 9, 12);
        assertThrows(ParkingException.class, () -> reserve(SARA, "STF-1", "S-02", 10, 11));
    }

    @Test
    void enforcesSpaceCategoryRules() {
        assertThrows(ParkingException.class, () -> reserve(OMAR, "MTR-77", "B-01", 9, 10));    // motorcycle in car space
        assertThrows(ParkingException.class, () -> reserve(MONA, "ABC-123", "A-04", 9, 10));   // car in EV space
        assertThrows(ParkingException.class, () -> reserve(MONA, "ABC-123", "A-03", 9, 10));   // no permit
        assertEquals("CONFIRMED", reserve(SARA, "EV-900", "A-03", 9, 10).getStatus());           // permit holder
    }

    @Test
    void rejectsPastPeriodsUnknownVehiclesAndDuplicates() {
        assertThrows(ParkingException.class, () -> facade.reserve(MONA, "ABC-123", "A-01", LocalDate.of(2026, 12, 1),
                LocalTime.of(7, 0), LocalTime.of(8, 0)));
        assertThrows(ParkingException.class, () -> reserve(MONA, "VIS-321", "A-01", 9, 10));  // not her car
        assertThrows(ParkingException.class, () -> facade.registerVehicle(OMAR, "abc-123", VehicleType.CAR));
        assertThrows(ParkingException.class, () -> facade.registerDriver("mona ahmed", DriverCategory.STUDENT, false));
    }

    // ------------------------------------------------------------ Strategy

    @Test
    void policiesDifferInAllocationAndFee() {
        assertThrows(ParkingException.class, () -> reserve(MONA, "ABC-123", "S-01", 9, 10));     // students: no staff spaces
        assertEquals(0, reserve(SARA, "EV-900", "S-01", 9, 12).getFee());                         // staff: free
        assertEquals(30, reserve(YOUSSEF, "VIS-321", "A-02", 9, 11).getFee());                    // visitor: 15/h
        assertEquals(10, reserve(MONA, "ABC-123", "A-01", 9, 11).getFee());                       // student: 5/h
        assertThrows(ParkingException.class, () -> reserve(MONA, "ABC-123", "B-01", 13, 14));    // student: 1 active
    }

    @Test
    void policyCanBeSwappedAtRuntime() {
        assertEquals(15, facade.quoteFee(MONA, "A-01", tomorrow, LocalTime.of(9, 0), LocalTime.of(12, 0)));
        facade.assignPolicy(DriverCategory.STUDENT, "Event day");
        assertEquals(50, facade.quoteFee(MONA, "A-01", tomorrow, LocalTime.of(9, 0), LocalTime.of(12, 0)));
        assertThrows(ParkingException.class, () -> reserve(MONA, "ABC-123", "A-01", 9, 14));     // event day: max 4 h
        assertEquals(50, reserve(MONA, "ABC-123", "A-01", 9, 13).getFee());
    }

    // ------------------------------------------------------------ State

    @Test
    void stateTransitionsAreEnforced() {
        Reservation r = reserve(SARA, "EV-900", "S-01", 9, 12);
        facade.checkIn(r.getId());
        assertEquals("PARKED", r.getStatus());
        assertThrows(ParkingException.class, () -> facade.cancel(r.getId()));
        facade.complete(r.getId());
        assertEquals("COMPLETED", r.getStatus());
        assertTrue(free("S-01", 9));
        assertThrows(ParkingException.class, () -> facade.complete(r.getId()));
        assertThrows(ParkingException.class, () -> facade.checkIn(r.getId()));
    }

    // ------------------------------------------------------------ Observer

    @Test
    void allObserversReactToEvents() {
        Reservation r = reserve(MONA, "ABC-123", "A-01", 9, 11);
        facade.cancel(r.getId());
        assertThrows(ParkingException.class, () -> reserve(MONA, "ABC-123", "S-01", 9, 10));

        assertEquals(List.of(ParkingEventType.RESERVED, ParkingEventType.CANCELLED, ParkingEventType.REJECTED),
                events.stream().map(ParkingEvent::getType).collect(Collectors.toList()));
        assertEquals(3, facade.notificationsFor(MONA).size());
        assertEquals(3, facade.auditLog().size());
        assertTrue(facade.occupancySummary().contains("0 active"));
    }

    // ------------------------------------------------------------ Command

    @Test
    void undoCancelReinstatesAndUndoReserveCancels() {
        Reservation r = reserve(MONA, "ABC-123", "A-01", 9, 11);
        facade.cancel(r.getId());
        facade.undoLast();
        assertEquals("CONFIRMED", r.getStatus());
        facade.undoLast();
        assertEquals("CANCELLED", r.getStatus());
        assertFalse(facade.canUndo());
        assertThrows(ParkingException.class, facade::undoLast);
        assertEquals(4, facade.commandHistory().size());
    }

    @Test
    void nonUndoableCommandClearsUndoStackAndFailuresAreNotRecorded() {
        assertThrows(ParkingException.class, () -> reserve(MONA, "ABC-123", "S-01", 9, 10));
        assertTrue(facade.commandHistory().isEmpty());
        Reservation r = reserve(SARA, "EV-900", "S-01", 9, 10);
        assertTrue(facade.canUndo());
        facade.checkIn(r.getId());
        assertFalse(facade.canUndo());
    }
}
