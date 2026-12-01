package edu.campus.parking.app;

import edu.campus.parking.facade.CampusParkingFacade;
import edu.campus.parking.model.DriverCategory;
import edu.campus.parking.model.SpaceCategory;
import edu.campus.parking.model.VehicleType;

import java.time.LocalTime;

/** In-memory sample zones, spaces, drivers and vehicles used by the GUI and the console demo. */
public final class SampleData {
    public static final String ZONE_A = "Zone A - Main Gate";
    public static final String ZONE_B = "Zone B - Engineering";
    public static final String ZONE_S = "Zone S - Staff Lot";

    private SampleData() { }

    public static void load(CampusParkingFacade facade) {
        LocalTime open = LocalTime.of(6, 0);
        LocalTime close = LocalTime.of(22, 0);
        facade.addSpace("A-01", ZONE_A, SpaceCategory.STANDARD, open, close);
        facade.addSpace("A-02", ZONE_A, SpaceCategory.STANDARD, open, close);
        facade.addSpace("A-03", ZONE_A, SpaceCategory.ACCESSIBLE, open, close);
        facade.addSpace("A-04", ZONE_A, SpaceCategory.EV_CHARGING, open, close);
        facade.addSpace("A-M1", ZONE_A, SpaceCategory.MOTORCYCLE, open, close);
        facade.addSpace("B-01", ZONE_B, SpaceCategory.STANDARD, open, close);
        facade.addSpace("B-02", ZONE_B, SpaceCategory.STANDARD, open, close);
        facade.addSpace("S-01", ZONE_S, SpaceCategory.STAFF_RESERVED, open, close);
        facade.addSpace("S-02", ZONE_S, SpaceCategory.STAFF_RESERVED, open, close);

        facade.registerDriver("Mona Ahmed", DriverCategory.STUDENT, false);     // D001
        facade.registerVehicle("D001", "ABC-123", VehicleType.CAR);
        facade.registerDriver("Omar Khaled", DriverCategory.STUDENT, false);    // D002
        facade.registerVehicle("D002", "MTR-77", VehicleType.MOTORCYCLE);
        facade.registerDriver("Dr. Sara Hassan", DriverCategory.STAFF, true);   // D003
        facade.registerVehicle("D003", "EV-900", VehicleType.ELECTRIC_CAR);
        facade.registerDriver("Youssef Ali", DriverCategory.VISITOR, false);    // D004
        facade.registerVehicle("D004", "VIS-321", VehicleType.CAR);
    }
}
