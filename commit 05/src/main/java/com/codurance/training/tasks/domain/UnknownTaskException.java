package com.codurance.training.tasks.domain;

public final class UnknownTaskException extends RuntimeException {
    private final TaskId id;

    public UnknownTaskException(TaskId id) {
        super("Unknown task: " + id);
        this.id = id;
    }

    public TaskId taskId() {
        return id;
    }
}
