package com.studentpm.model;

import java.util.Objects;

/** Shared identity and display information for users in the project domain. */
public abstract class User {
    private final String id;
    private final String name;

    protected User(String id, String name) {
        this.id = requireText(id, "User ID");
        this.name = requireText(name, "User name");
    }

    public final String getId() { return id; }
    public final String getName() { return name; }
    public abstract String getRole();

    private static String requireText(String value, String field) {
        if (value == null || value.isBlank()) throw new IllegalArgumentException(field + " is required.");
        return value.trim();
    }

    @Override
    public final boolean equals(Object other) {
        return other instanceof User user && id.equals(user.id);
    }

    @Override
    public final int hashCode() {
        return Objects.hash(id);
    }
}
