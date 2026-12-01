package edu.campus.parking.policy;

import edu.campus.parking.model.DriverCategory;

import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Holds the available policies and which one is assigned to each driver category.
 * Re-assigning here changes the service's behaviour at runtime (interchangeable strategies).
 */
public final class PolicyRegistry {
    private final Map<String, ParkingPolicy> available = new LinkedHashMap<>();
    private final Map<DriverCategory, ParkingPolicy> assigned = new EnumMap<>(DriverCategory.class);

    public void register(ParkingPolicy policy) {
        available.put(policy.getName(), policy);
    }

    public void assign(DriverCategory category, String policyName) {
        ParkingPolicy policy = available.get(policyName);
        if (policy == null) {
            throw new IllegalArgumentException("Unknown policy: " + policyName);
        }
        assigned.put(category, policy);
    }

    public ParkingPolicy policyFor(DriverCategory category) {
        ParkingPolicy policy = assigned.get(category);
        if (policy == null) {
            throw new IllegalStateException("No policy assigned to " + category);
        }
        return policy;
    }

    public List<ParkingPolicy> getAvailable() {
        return Collections.unmodifiableList(new ArrayList<>(available.values()));
    }

    /** Default configuration: each driver category gets its own policy. */
    public static PolicyRegistry withDefaults() {
        PolicyRegistry registry = new PolicyRegistry();
        registry.register(new StaffParkingPolicy());
        registry.register(new StudentParkingPolicy());
        registry.register(new VisitorParkingPolicy());
        registry.register(new EventDayPolicy());
        registry.assign(DriverCategory.STAFF, "Staff");
        registry.assign(DriverCategory.STUDENT, "Student");
        registry.assign(DriverCategory.VISITOR, "Visitor");
        return registry;
    }
}
