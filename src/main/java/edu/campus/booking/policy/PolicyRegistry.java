package edu.campus.booking.policy;

import edu.campus.booking.model.UserCategory;

import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Holds the available policies and which one is currently assigned to each user category.
 * Swapping a policy here changes the behaviour of the booking service at runtime
 * (the "interchangeable" part of the Strategy pattern).
 */
public final class PolicyRegistry {
    private final Map<String, BookingPolicy> available = new LinkedHashMap<>();
    private final Map<UserCategory, BookingPolicy> assigned = new EnumMap<>(UserCategory.class);

    public void register(BookingPolicy policy) {
        available.put(policy.getName(), policy);
    }

    public void assign(UserCategory category, String policyName) {
        BookingPolicy policy = available.get(policyName);
        if (policy == null) {
            throw new IllegalArgumentException("Unknown policy: " + policyName);
        }
        assigned.put(category, policy);
    }

    public BookingPolicy policyFor(UserCategory category) {
        BookingPolicy policy = assigned.get(category);
        if (policy == null) {
            throw new IllegalStateException("No policy assigned to " + category);
        }
        return policy;
    }

    public List<BookingPolicy> getAvailable() {
        return Collections.unmodifiableList(new ArrayList<>(available.values()));
    }

    /** Default configuration: students use the standard policy, staff the priority policy. */
    public static PolicyRegistry withDefaults() {
        PolicyRegistry registry = new PolicyRegistry();
        registry.register(new StudentStandardPolicy());
        registry.register(new StaffPriorityPolicy());
        registry.register(new ExamPeriodPolicy());
        registry.assign(UserCategory.STUDENT, "Student standard");
        registry.assign(UserCategory.STAFF, "Staff priority");
        return registry;
    }
}
