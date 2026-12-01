package edu.campus.booking.model;

import java.util.Objects;

/** A registered campus user who can book facilities. */
public final class User {
    private final String id;
    private final String name;
    private final UserCategory category;

    public User(String id, String name, UserCategory category) {
        this.id = Objects.requireNonNull(id);
        this.name = Objects.requireNonNull(name);
        this.category = Objects.requireNonNull(category);
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public UserCategory getCategory() { return category; }

    @Override
    public String toString() {
        return name + " (" + id + ", " + category + ")";
    }
}
