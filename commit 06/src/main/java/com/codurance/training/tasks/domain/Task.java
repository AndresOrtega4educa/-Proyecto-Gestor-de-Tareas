package com.codurance.training.tasks.domain;

public final class Task {
    private final TaskId id;
    private final Description description;
    private Status status = Status.PENDING;
    private Deadline deadline = Deadline.none();

    Task(TaskId id, Description description) {
        this.id = id;
        this.description = description;
    }

    void markDone() {
        status = Status.DONE;
    }

    void markPending() {
        status = Status.PENDING;
    }

    void setDeadline(Deadline deadline) {
        this.deadline = deadline;
    }

    boolean isPendingDueOn(Day day) {
        return status == Status.PENDING && deadline.isOn(day);
    }

    boolean hasId(TaskId candidate) {
        return id.equals(candidate);
    }

    void describeTo(TaskListing listing) {
        listing.task(id, description, status, deadline);
    }
}
