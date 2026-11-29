package com.studentpm.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/** Represents a team of students responsible for a project. */
public class Team {
    private String name;
    private final List<String> members = new ArrayList<>();

    public Team(String name) {
        if (name == null || name.isBlank())
            throw new IllegalArgumentException("Team name is required.");
        this.name = name.trim();
    }

    public String getName() { return name; }
    public void setName(String name) {
        if (name == null || name.isBlank())
            throw new IllegalArgumentException("Team name is required.");
        this.name = name.trim();
    }

    public List<String> getMembers() { return Collections.unmodifiableList(members); }

    public void addMember(String member) {
        if (member == null || member.isBlank())
            throw new IllegalArgumentException("Member name is required.");
        members.add(member.trim());
    }

    public boolean removeMember(String member) {
        return members.remove(member == null ? null : member.trim());
    }

    @Override public boolean equals(Object other) {
        return other instanceof Team t && name.equalsIgnoreCase(t.name);
    }
    @Override public int hashCode() { return Objects.hash(name.toLowerCase()); }
    @Override public String toString() { return name + " (" + members.size() + " member(s))"; }
}
