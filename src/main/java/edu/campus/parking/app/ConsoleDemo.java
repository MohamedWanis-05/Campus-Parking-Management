package edu.campus.parking.app;

import edu.campus.parking.facade.CampusParkingFacade;
import edu.campus.parking.model.Driver;
import edu.campus.parking.model.DriverCategory;
import edu.campus.parking.model.ParkingException;
import edu.campus.parking.model.Reservation;
import edu.campus.parking.model.TimeSlot;
import edu.campus.parking.model.VehicleType;

import java.io.PrintStream;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.function.Supplier;
import java.util.stream.Collectors;

/**
 * Reproducible, scripted version of the Scenario C "minimum demonstration".
 * Run with {@code mvn compile exec:java -Dexec.args=--console}. Each step names the patterns it
 * exercises. It talks to the system only through the facade, exactly like the GUI controller.
 */
public final class ConsoleDemo {
    private final PrintStream out;
    private final CampusParkingFacade facade = new CampusParkingFacade();
    private int step = 0;

    public ConsoleDemo(PrintStream out) {
        this.out = out;
    }

    private static LocalTime h(int hour) {
        return LocalTime.of(hour, 0);
    }

    public void run() {
        LocalDate day = facade.today().plusDays(1);

        section("Create spaces and drivers (sample data)  [Facade]");
        SampleData.load(facade);
        facade.getSpaces().forEach(s -> out.printf("  %-5s %-15s %-21s %s%n",
                s.getId(), s.getCategory(), s.getZone(), s.getOpeningHours()));
        Driver laila = facade.registerDriver("Laila Mostafa", DriverCategory.STUDENT, false);
        facade.registerVehicle(laila.getId(), "LMN-555", VehicleType.CAR);
        facade.getDrivers().forEach(d -> out.printf("  %-34s vehicles: %-24s policy: %s%n",
                d, d.getVehicleList(), facade.policyFor(d.getCategory())));
        out.println("  Capacity " + day + " 10:00-11:00:");
        out.print(indent(facade.capacitySummary(day, h(10), h(11))));

        section("Reserve under the STUDENT policy  [Command + Strategy + State + Observer]");
        Reservation mona = attempt("Mona (ABC-123) reserves A-01 " + day + " 09:00-12:00",
                () -> facade.reserve("D001", "ABC-123", "A-01", day, h(9), h(12)));

        section("Reserve under the STAFF and VISITOR policies  [Strategy]");
        Reservation sara = attempt("Dr. Sara (EV-900) reserves staff space S-01 08:00-17:00",
                () -> facade.reserve("D003", "EV-900", "S-01", day, h(8), h(17)));
        attempt("Youssef (visitor) tries staff space S-02 10:00-12:00",
                () -> facade.reserve("D004", "VIS-321", "S-02", day, h(10), h(12)));
        Reservation youssef = attempt("Youssef (visitor) reserves A-02 10:00-12:00",
                () -> facade.reserve("D004", "VIS-321", "A-02", day, h(10), h(12)));
        out.println("  -> same 2-hour standard space: student pays "
                + facade.quoteFee("D001", "A-02", day, h(10), h(12)) + " EGP, visitor pays "
                + facade.quoteFee("D004", "A-02", day, h(10), h(12)) + " EGP, staff pays "
                + facade.quoteFee("D003", "A-02", day, h(10), h(12)) + " EGP");

        section("Conflicting and invalid requests");
        attempt("Laila tries A-01 10:00-11:00 (overlaps Mona's reservation)",
                () -> facade.reserve(laila.getId(), "LMN-555", "A-01", day, h(10), h(11)));
        attempt("Mona repeats her reservation",
                () -> facade.reserve("D001", "ABC-123", "A-01", day, h(9), h(12)));
        attempt("Omar parks a motorcycle in standard space B-01",
                () -> facade.reserve("D002", "MTR-77", "B-01", day, h(9), h(10)));
        attempt("Laila parks a petrol car in EV space A-04",
                () -> facade.reserve(laila.getId(), "LMN-555", "A-04", day, h(9), h(10)));
        attempt("Laila uses accessible space A-03 without a permit",
                () -> facade.reserve(laila.getId(), "LMN-555", "A-03", day, h(9), h(10)));
        attempt("Laila tries staff space S-02",
                () -> facade.reserve(laila.getId(), "LMN-555", "S-02", day, h(9), h(10)));
        attempt("Omar reserves motorcycle space A-M1 09:00-11:00",
                () -> facade.reserve("D002", "MTR-77", "A-M1", day, h(9), h(11)));

        section("Swap the student policy at runtime to 'Event day'  [Strategy]");
        quote(laila, "B-01", day, 10, 15);
        facade.assignPolicy(DriverCategory.STUDENT, "Event day");
        out.println("  Student policy is now: " + facade.policyFor(DriverCategory.STUDENT).describe());
        attempt("Laila tries B-01 10:00-15:00 (event day allows max 4 h)",
                () -> facade.reserve(laila.getId(), "LMN-555", "B-01", day, h(10), h(15)));
        Reservation lailaRes = attempt("Laila reserves B-01 10:00-14:00 (flat event fee)",
                () -> facade.reserve(laila.getId(), "LMN-555", "B-01", day, h(10), h(14)));
        facade.assignPolicy(DriverCategory.STUDENT, "Student");
        out.println("  Student policy restored to: " + facade.policyFor(DriverCategory.STUDENT));

        section("Cancel a reservation and verify released capacity  [Command + State + Observer]");
        out.println("  Capacity before, 10:00-11:00:");
        out.print(indent(facade.capacitySummary(day, h(10), h(11))));
        attemptVoid("Cancel " + mona.getId(), () -> facade.cancel(mona.getId()));
        printFreeSlots("A-01", day);
        out.println("  Capacity after, 10:00-11:00:");
        out.print(indent(facade.capacitySummary(day, h(10), h(11))));

        section("Undo the cancellation  [Command]");
        attemptVoid("Undo last command", () -> out.println("  " + facade.undoLast()));
        out.println("  " + mona);
        printFreeSlots("A-01", day);

        section("Complete reservations and invalid status changes  [State]");
        attemptVoid("Vehicle EV-900 checks in (" + sara.getId() + ")", () -> facade.checkIn(sara.getId()));
        attemptVoid("Cancel " + sara.getId() + " while parked", () -> facade.cancel(sara.getId()));
        attemptVoid("Vehicle leaves: complete " + sara.getId(), () -> facade.complete(sara.getId()));
        attemptVoid("Complete " + sara.getId() + " again", () -> facade.complete(sara.getId()));
        attemptVoid("Cancel " + youssef.getId(), () -> facade.cancel(youssef.getId()));
        attemptVoid("Check in cancelled " + youssef.getId(), () -> facade.checkIn(youssef.getId()));
        printFreeSlots("S-01", day);

        section("Reservations per driver");
        for (Driver d : facade.getDrivers()) {
            out.println("  " + d.getName() + ":");
            facade.getReservationsOf(d.getId()).forEach(r -> out.println("     " + r));
        }

        section("Observer #1: driver notifications");
        for (Driver d : facade.getDrivers()) {
            out.println("  Inbox of " + d.getName() + ":");
            facade.notificationsFor(d.getId()).forEach(n -> out.println("     " + n));
        }
        section("Observer #2: audit log");
        facade.auditLog().forEach(e -> out.println("  " + e));
        section("Observer #3: occupancy monitor");
        out.print(indent(facade.occupancySummary()));
        section("Command history");
        facade.commandHistory().forEach(c -> out.println("  " + c));
        out.println();
        out.println("Demo finished. Reservations made: " + facade.getReservations().size()
                + (lailaRes == null ? "" : ", event-day fee charged: " + lailaRes.getFee() + " EGP"));
    }

    private void quote(Driver d, String space, LocalDate day, int from, int to) {
        out.println("  Quote for " + d.getName() + " on " + space + ": "
                + facade.quoteFee(d.getId(), space, day, h(from), h(to)) + " EGP under '"
                + facade.policyFor(d.getCategory()) + "' (quote only, " + from + ":00-" + to + ":00)");
    }

    private void section(String title) {
        out.println();
        out.println("=== " + (++step) + ". " + title + " ===");
    }

    private Reservation attempt(String label, Supplier<Reservation> action) {
        try {
            Reservation r = action.get();
            out.println("  OK       " + label + " -> " + r);
            return r;
        } catch (ParkingException e) {
            out.println("  REJECTED " + label + " -> " + e.getMessage());
            return null;
        }
    }

    private void attemptVoid(String label, Runnable action) {
        try {
            action.run();
            out.println("  OK       " + label);
        } catch (ParkingException e) {
            out.println("  REJECTED " + label + " -> " + e.getMessage());
        }
    }

    private void printFreeSlots(String spaceId, LocalDate day) {
        out.println("  Free hours of " + spaceId + " on " + day + ": " + facade.freeSlots(spaceId, day).stream()
                .map(TimeSlot::getStart).map(LocalTime::toString).collect(Collectors.joining(" ")));
    }

    private static String indent(String text) {
        return text.lines().map(l -> "    " + l + System.lineSeparator()).collect(Collectors.joining());
    }
}
