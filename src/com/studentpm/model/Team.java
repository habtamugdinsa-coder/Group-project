package com.studentpm.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Objects;

/** Represents a team of students responsible for a project. */
public class Team {
    private final String id;
    private String name;
    private final List<Student> members = new ArrayList<>();

    public Team(String id, String name) {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("Team ID is required.");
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
            throw new IllegalArgumentException("Team name is required.");
        }
        return name.trim();
    }

    public List<Student> getMembers() {
        return Collections.unmodifiableList(members);
    }

    public boolean addMember(Student student) {
        if (student == null) {
            throw new IllegalArgumentException("Student cannot be null.");
        }
        if (members.contains(student)) {
            return false;
        }
        members.add(student);
        return true;
    }

    public boolean removeMember(Student student) {
        if (student == null) {
            return false;
        }
        return members.remove(student);
    }

    public boolean removeMemberById(String studentId) {
        if (studentId == null || studentId.isBlank()) {
            return false;
        }
        String target = studentId.trim();
        return members.removeIf(member -> member.getId().equalsIgnoreCase(target));
    }

    public boolean hasMember(Student student) {
        return student != null && members.contains(student);
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        return other instanceof Team team && id.equalsIgnoreCase(team.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id.toLowerCase(Locale.ROOT));
    }

    @Override
    public String toString() {
        return id + " - " + name + " (" + members.size() + " member(s))";
    }
}
