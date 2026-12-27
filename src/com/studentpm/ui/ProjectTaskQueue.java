package com.studentpm.ui;

import com.studentpm.services.ProjectManager;
import javafx.application.Platform;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.function.Consumer;
import java.util.function.Function;

/** Serializes local project operations away from the JavaFX application thread. */
public final class ProjectTaskQueue implements AutoCloseable {
    private final ExecutorService executor = Executors.newSingleThreadExecutor(task -> {
        Thread thread = new Thread(task, "student-project-manager-io");
        thread.setDaemon(true);
        return thread;
    });
    private ProjectManager manager;

    public void initialize(Runnable onSuccess, Consumer<RuntimeException> onFailure) {
        executor.execute(() -> {
            try {
                if (manager == null) manager = new ProjectManager();
                Platform.runLater(onSuccess);
            } catch (RuntimeException error) {
                Platform.runLater(() -> onFailure.accept(error));
            }
        });
    }

    public <T> void submit(
            Function<ProjectManager, T> operation,
            Consumer<T> onSuccess,
            Consumer<RuntimeException> onFailure) {
        executor.execute(() -> {
            try {
                if (manager == null) {
                    throw new IllegalStateException("Project data is still loading. Try again shortly.");
                }
                T result = operation.apply(manager);
                Platform.runLater(() -> onSuccess.accept(result));
            } catch (RuntimeException error) {
                Platform.runLater(() -> onFailure.accept(error));
            }
        });
    }

    @Override
    public void close() {
        executor.shutdown();
    }
}
