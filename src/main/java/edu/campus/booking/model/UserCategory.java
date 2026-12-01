package edu.campus.booking.model;

/** The kind of campus user. Each category is mapped to a booking policy (Strategy). */
public enum UserCategory {
    STUDENT("Student"),
    STAFF("Staff");

    private final String label;

    UserCategory(String label) {
        this.label = label;
    }

    @Override
    public String toString() {
        return label;
    }
}
