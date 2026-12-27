package com.studentpm.app;

import com.studentpm.services.ProjectManager;

import java.io.IOException;

public final class StudentProjectManagerApp {
    private StudentProjectManagerApp() {}

    public static void main(String[] args) throws IOException {
        ProjectManager manager = new ProjectManager();
        new ConsoleApplication(manager, System.in, System.out).run();
    }
}
