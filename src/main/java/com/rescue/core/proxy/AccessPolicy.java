package com.rescue.core.proxy;

import com.rescue.modules.user.model.Role;

import java.util.EnumMap;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

/**
 * Defines which {@link Role}s are allowed to perform {@link Operation}s on each resource.
 */
public class AccessPolicy {
    private static final AccessPolicy DEFAULT = buildDefaultPolicy();

    private final Map<Role, Map<String, Set<Operation>>> rules = new EnumMap<>(Role.class);

    public AccessPolicy() {
        for (Role role : Role.values()) {
            rules.put(role, new HashMap<>());
        }
    }

    public static AccessPolicy defaultPolicy() {
        return DEFAULT;
    }

    public AccessPolicy allow(Role role, String resource, Operation... operations) {
        Set<Operation> allowed = rules.get(role)
                .computeIfAbsent(resource.toLowerCase(), k -> EnumSet.noneOf(Operation.class));
        for (Operation op : operations) {
            allowed.add(op);
        }
        return this;
    }

    public boolean isAllowed(Role role, String resource, Operation operation) {
        if (role == null || resource == null || operation == null) {
            return false;
        }
        if (role == Role.ADMIN) {
            return true; // Admin has full access across all resources
        }
        Set<Operation> allowed = rules.get(role).get(resource.toLowerCase());
        return allowed != null && allowed.contains(operation);
    }

    public void checkAccess(Role role, String resource, Operation operation) {
        if (!isAllowed(role, resource, operation)) {
            String roleName = (role == null) ? "Guest (not logged in)" : role.getDisplayName();
            throw new SecurityException(
                    "Access denied: " + roleName + " cannot " + operation + " on '" + resource + "'."
            );
        }
    }

    private static AccessPolicy buildDefaultPolicy() {
        AccessPolicy policy = new AccessPolicy();

        // VOLUNTEER: manage animals, adopters, volunteers, events, registrations, messages; read lookups
        policy.allow(Role.VOLUNTEER, "animals", Operation.READ, Operation.WRITE)
                .allow(Role.VOLUNTEER, "adopters", Operation.READ, Operation.WRITE)
                .allow(Role.VOLUNTEER, "volunteers", Operation.READ, Operation.WRITE)
                .allow(Role.VOLUNTEER, "events", Operation.READ, Operation.WRITE)
                .allow(Role.VOLUNTEER, "registrations", Operation.READ, Operation.WRITE)
                .allow(Role.VOLUNTEER, "messages", Operation.READ, Operation.WRITE)
                .allow(Role.VOLUNTEER, "lookups", Operation.READ);

        // DONOR: make and view donations/donors/payments; browse animals and events
        policy.allow(Role.DONOR, "donations", Operation.READ, Operation.WRITE)
                .allow(Role.DONOR, "donors", Operation.READ, Operation.WRITE)
                .allow(Role.DONOR, "payments", Operation.READ, Operation.WRITE)
                .allow(Role.DONOR, "animals", Operation.READ)
                .allow(Role.DONOR, "events", Operation.READ);

        // ADMIN: full access handled in isAllowed() (including users, lookups, audit, deletes)
        return policy;
    }
}