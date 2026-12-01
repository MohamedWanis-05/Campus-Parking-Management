package edu.campus.parking.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

/** A registered driver with one or more vehicles. */
public final class Driver {
    private final String id;
    private final String name;
    private final DriverCategory category;
    private final boolean accessibilityPermit;
    private final List<Vehicle> vehicles = new ArrayList<>();

    public Driver(String id, String name, DriverCategory category, boolean accessibilityPermit) {
        this.id = Objects.requireNonNull(id);
        this.name = Objects.requireNonNull(name);
        this.category = Objects.requireNonNull(category);
        this.accessibilityPermit = accessibilityPermit;
    }

    public void addVehicle(Vehicle vehicle) {
        vehicles.add(Objects.requireNonNull(vehicle));
    }

    public Optional<Vehicle> vehicle(String plate) {
        return vehicles.stream().filter(v -> v.getPlate().equalsIgnoreCase(plate)).findFirst();
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public DriverCategory getCategory() { return category; }
    public boolean hasAccessibilityPermit() { return accessibilityPermit; }
    public List<Vehicle> getVehicles() { return Collections.unmodifiableList(vehicles); }

    public String getVehicleList() {
        return vehicles.isEmpty() ? "-" : vehicles.stream().map(Vehicle::toString)
                .reduce((a, b) -> a + ", " + b).orElse("");
    }

    @Override
    public String toString() {
        return name + " (" + id + ", " + category + ")";
    }
}
