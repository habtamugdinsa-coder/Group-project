package com.studentpm.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

/** Represents a team of students responsible for a project. */
public class Team {
    private String name;
    private final List<Student> members = new ArrayList<>();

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

    public List<Student> getMembers() { return Collections.unmodifiableList(members); }

    public void addMember(Student member) {
        if (member == null) throw new IllegalArgumentException("Team member is required.");
        if (findMember(member.getId()).isPresent()) {
            throw new IllegalArgumentException("Student ID already belongs to this team: " + member.getId());
        }
        members.add(member);
    }

    public boolean removeMember(String studentId) {
        return studentId != null && members.removeIf(member -> member.getId().equals(studentId.trim()));
    }

    public Optional<Student> findMember(String studentId) {
        if (studentId == null) return Optional.empty();
        return members.stream().filter(member -> member.getId().equals(studentId.trim())).findFirst();
    }

    @Override public String toString() { return name + " (" + members.size() + " member(s))"; }
}
