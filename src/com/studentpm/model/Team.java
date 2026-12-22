package com.studentpm.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** A group of students. (Member 2) */
public class Team {
    private final String id;
    private final String name;
    private final List<Student> members = new ArrayList<>();

    public Team(String id, String name) {
        this.id = id;
        this.name = name;
    }

    public String getId() { return id; }
    public String getName() { return name; }

    public boolean addMember(Student student) {
        if (members.contains(student)) {
            return false;
        }
        members.add(student);
        return true;
    }

    public boolean removeMember(Student student) {
        return members.remove(student);
    }

    public boolean hasMember(Student student) {
        return members.contains(student);
    }

    public List<Student> getMembers() {
        return Collections.unmodifiableList(members);
    }

    @Override
    public String toString() {
        return id + " - " + name + " (" + members.size() + " members)";
    }
}
