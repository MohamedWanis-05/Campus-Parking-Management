package edu.campus.booking.model;

/** Types of shared campus facilities. */
public enum FacilityType {
    STUDY_ROOM("Study room"),
    MEETING_ROOM("Meeting room"),
    COMPUTER_LAB("Computer lab"),
    SPORTS_COURT("Sports court");

    private final String label;

    FacilityType(String label) {
        this.label = label;
    }

    @Override
    public String toString() {
        return label;
    }
}
