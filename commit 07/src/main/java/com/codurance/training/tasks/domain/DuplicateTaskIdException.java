package com.codurance.training.tasks.domain;

public final class DuplicateTaskIdException extends RuntimeException {
    private final TaskId id;

    public DuplicateTaskIdException(TaskId id) {
        super("Duplicate task ID: " + id);
        this.id = id;
    }

    public TaskId taskId() {
        return id;
    }
}
