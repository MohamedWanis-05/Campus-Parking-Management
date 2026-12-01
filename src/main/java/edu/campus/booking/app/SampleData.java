package edu.campus.booking.app;

import edu.campus.booking.facade.CampusBookingFacade;
import edu.campus.booking.model.FacilityType;
import edu.campus.booking.model.UserCategory;

import java.time.LocalTime;

/** In-memory sample facilities and users used by both the GUI and the console demo. */
public final class SampleData {
    private SampleData() { }

    public static void load(CampusBookingFacade facade) {
        facade.addFacility("SR-101", "Study Room A", FacilityType.STUDY_ROOM, 6, LocalTime.of(8, 0), LocalTime.of(22, 0));
        facade.addFacility("SR-102", "Study Room B", FacilityType.STUDY_ROOM, 4, LocalTime.of(8, 0), LocalTime.of(22, 0));
        facade.addFacility("MR-201", "Meeting Room 1", FacilityType.MEETING_ROOM, 12, LocalTime.of(8, 0), LocalTime.of(18, 0));
        facade.addFacility("LAB-301", "Computer Lab 3", FacilityType.COMPUTER_LAB, 30, LocalTime.of(9, 0), LocalTime.of(17, 0));
        facade.addFacility("CT-01", "Basketball Court", FacilityType.SPORTS_COURT, 10, LocalTime.of(7, 0), LocalTime.of(23, 0));

        facade.registerUser("Mona Ahmed", UserCategory.STUDENT);    // U001
        facade.registerUser("Omar Khaled", UserCategory.STUDENT);   // U002
        facade.registerUser("Dr. Sara Hassan", UserCategory.STAFF); // U003
    }
}
