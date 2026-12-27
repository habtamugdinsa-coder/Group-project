package com.studentpm.services;

import com.studentpm.model.Project;

import java.util.List;

/** Abstraction for loading and saving project data. */
public interface ProjectRepository {
    List<Project> load();
    void save(List<Project> projects);
}
