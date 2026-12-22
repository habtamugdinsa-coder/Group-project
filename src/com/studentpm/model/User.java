package com.studentpm.model;

import java.util.Locale;
import java.util.Objects;

/** A person who uses the system. */
public class User {
    private final String id;
    private String name;

    public User(String id, String name) {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("User ID is required.");
        }
        this.id = id.trim();
        this.name = requireName(name);
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = requireName(name);
    }

    private static String requireName(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Name is required.");
        }
        return name.trim();
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        return other instanceof User user && id.equalsIgnoreCase(user.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id.toLowerCase(Locale.ROOT));
    }

    @Override
    public String toString() {
        return id + " - " + name;
    }
}
