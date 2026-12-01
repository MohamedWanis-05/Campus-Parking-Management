package edu.campus.parking.model;

/** Category of a parking space and the vehicle types it physically accepts. */
public enum SpaceCategory {
    STANDARD("Standard"),
    ACCESSIBLE("Accessible"),
    EV_CHARGING("EV charging"),
    MOTORCYCLE("Motorcycle"),
    STAFF_RESERVED("Staff reserved");

    private final String label;

    SpaceCategory(String label) {
        this.label = label;
    }

    /** Space/category rule that applies to everybody, whatever their policy. */
    public boolean accepts(VehicleType type) {
        switch (this) {
            case MOTORCYCLE:
                return type == VehicleType.MOTORCYCLE;
            case EV_CHARGING:
                return type == VehicleType.ELECTRIC_CAR;
            default:
                return type != VehicleType.MOTORCYCLE; // car spaces are for cars
        }
    }

    @Override
    public String toString() {
        return label;
    }
}
