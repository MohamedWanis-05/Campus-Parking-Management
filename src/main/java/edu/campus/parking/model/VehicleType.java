package edu.campus.parking.model;

/** Simple vehicle categories; they decide which space categories a vehicle may use. */
public enum VehicleType {
    CAR("Car"),
    ELECTRIC_CAR("Electric car"),
    MOTORCYCLE("Motorcycle");

    private final String label;

    VehicleType(String label) {
        this.label = label;
    }

    @Override
    public String toString() {
        return label;
    }
}
