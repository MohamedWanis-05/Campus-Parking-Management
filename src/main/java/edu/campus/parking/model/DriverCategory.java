package edu.campus.parking.model;

/** The kind of driver. Each category is mapped to a parking policy (Strategy). */
public enum DriverCategory {
    STUDENT("Student"),
    STAFF("Staff"),
    VISITOR("Visitor");

    private final String label;

    DriverCategory(String label) {
        this.label = label;
    }

    @Override
    public String toString() {
        return label;
    }
}
