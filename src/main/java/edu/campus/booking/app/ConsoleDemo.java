package edu.campus.booking.app;

import edu.campus.booking.facade.CampusBookingFacade;
import edu.campus.booking.model.Booking;
import edu.campus.booking.model.BookingException;
import edu.campus.booking.model.Facility;
import edu.campus.booking.model.TimeSlot;
import edu.campus.booking.model.User;
import edu.campus.booking.model.UserCategory;

import java.io.PrintStream;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Reproducible, scripted demonstration of the "minimum demonstration" of Scenario D.
 * Run with {@code mvn compile exec:java -Dexec.args=--console}. Each step prints which pattern it exercises.
 * It uses only the facade, exactly like the GUI controller does.
 */
public final class ConsoleDemo {
    private final PrintStream out;
    private final CampusBookingFacade facade = new CampusBookingFacade();
    private int step = 0;

    public ConsoleDemo(PrintStream out) {
        this.out = out;
    }

    public void run() {
        LocalDate day = facade.today().plusDays(1);
        LocalTime t9 = LocalTime.of(9, 0);

        section("Create facilities, users and time slots (sample data)  [Facade]");
        SampleData.load(facade);
        facade.getFacilities().forEach(f -> out.printf("  %-8s %-17s %-13s cap %2d  open %s%n",
                f.getId(), f.getName(), f.getType(), f.getCapacity(), f.getOpeningHours()));
        facade.getUsers().forEach(u -> out.println("  " + u + "  -> policy: " + facade.policyFor(u.getCategory())));
        printFreeSlots("SR-101", day);

        section("Book a slot under the STUDENT policy  [Command + Strategy + Observer + State]");
        Booking mona = attempt("Mona books Study Room A " + day + " 10:00-12:00",
                () -> facade.book("U001", "SR-101", day, t9.plusHours(1), t9.plusHours(3), 4));

        section("Book a slot under the STAFF policy (3 hours, meeting room)  [Strategy]");
        Booking sara = attempt("Dr. Sara books Meeting Room 1 " + day + " 10:00-13:00",
                () -> facade.book("U003", "MR-201", day, t9.plusHours(1), t9.plusHours(4), 8));

        section("Same request is invalid under the student policy  [Strategy]");
        attempt("Omar (student) tries Meeting Room 1 " + day + " 14:00-15:00",
                () -> facade.book("U002", "MR-201", day, LocalTime.of(14, 0), LocalTime.of(15, 0), 3));
        attempt("Omar (student) tries Study Room B for 3 hours",
                () -> facade.book("U002", "SR-102", day, LocalTime.of(14, 0), LocalTime.of(17, 0), 3));

        section("Invalid requests: overlapping slot, excessive capacity, duplicate");
        attempt("Omar tries Study Room A 11:00-12:00 (overlaps Mona's booking)",
                () -> facade.book("U002", "SR-101", day, LocalTime.of(11, 0), LocalTime.of(12, 0), 2));
        attempt("Omar tries Study Room B with 8 attendees (capacity 4)",
                () -> facade.book("U002", "SR-102", day, LocalTime.of(14, 0), LocalTime.of(15, 0), 8));
        attempt("Mona repeats her exact booking",
                () -> facade.book("U001", "SR-101", day, t9.plusHours(1), t9.plusHours(3), 4));

        section("Swap the student policy at runtime to 'Exam period'  [Strategy]");
        facade.assignPolicy(UserCategory.STUDENT, "Exam period");
        out.println("  Student policy is now: " + facade.policyFor(UserCategory.STUDENT).describe());
        Booking omar = attempt("Omar books Study Room B 14:00-17:00 (3 h now allowed)",
                () -> facade.book("U002", "SR-102", day, LocalTime.of(14, 0), LocalTime.of(17, 0), 3));
        attempt("Omar tries a second booking (exam period allows only 1)",
                () -> facade.book("U002", "LAB-301", day, LocalTime.of(9, 0), LocalTime.of(10, 0), 1));
        facade.assignPolicy(UserCategory.STUDENT, "Student standard");
        out.println("  Student policy restored to: " + facade.policyFor(UserCategory.STUDENT));

        section("Cancel a booking and show the released slot  [Command + State + Observer]");
        attemptVoid("Cancel " + mona.getId(), () -> facade.cancel(mona.getId()));
        printFreeSlots("SR-101", day);

        section("Undo the cancellation  [Command]");
        attemptVoid("Undo last command", () -> out.println("  " + facade.undoLast()));
        out.println("  " + mona);
        printFreeSlots("SR-101", day);

        section("Booking lifecycle and invalid status changes  [State]");
        attemptVoid("Check in " + sara.getId(), () -> facade.checkIn(sara.getId()));
        attemptVoid("Cancel " + sara.getId() + " while checked in", () -> facade.cancel(sara.getId()));
        attemptVoid("Complete " + sara.getId(), () -> facade.complete(sara.getId()));
        attemptVoid("Complete " + sara.getId() + " again", () -> facade.complete(sara.getId()));
        attemptVoid("Cancel " + omar.getId(), () -> facade.cancel(omar.getId()));
        attemptVoid("Check in cancelled " + omar.getId(), () -> facade.checkIn(omar.getId()));

        section("List each user's bookings");
        for (User u : facade.getUsers()) {
            out.println("  " + u.getName() + ":");
            facade.getBookingsOf(u.getId()).forEach(b -> out.println("     " + b));
        }

        section("Observer #1: user notifications");
        for (User u : facade.getUsers()) {
            out.println("  Inbox of " + u.getName() + ":");
            facade.notificationsFor(u.getId()).forEach(n -> out.println("     " + n));
        }
        section("Observer #2: audit log");
        facade.auditLog().forEach(e -> out.println("  " + e));
        section("Observer #3: occupancy summary");
        out.print(indent(facade.occupancySummary()));
        section("Command history");
        facade.commandHistory().forEach(h -> out.println("  " + h));
        out.println();
        out.println("Demo finished.");
    }

    private void section(String title) {
        out.println();
        out.println("=== " + (++step) + ". " + title + " ===");
    }

    private Booking attempt(String label, java.util.function.Supplier<Booking> action) {
        try {
            Booking b = action.get();
            out.println("  OK       " + label + " -> " + b);
            return b;
        } catch (BookingException e) {
            out.println("  REJECTED " + label + " -> " + e.getMessage());
            return null;
        }
    }

    private void attemptVoid(String label, Runnable action) {
        try {
            action.run();
            out.println("  OK       " + label);
        } catch (BookingException e) {
            out.println("  REJECTED " + label + " -> " + e.getMessage());
        }
    }

    private void printFreeSlots(String facilityId, LocalDate day) {
        Facility f = facade.getFacilities().stream().filter(x -> x.getId().equals(facilityId)).findFirst().orElseThrow();
        List<TimeSlot> free = facade.freeSlots(facilityId, day);
        out.println("  Free slots of " + f.getName() + " on " + day + ": "
                + free.stream().map(s -> s.getStart().toString()).collect(Collectors.joining(" ")));
    }

    private static String indent(String text) {
        return text.lines().map(l -> "  " + l + System.lineSeparator()).collect(Collectors.joining());
    }
}
