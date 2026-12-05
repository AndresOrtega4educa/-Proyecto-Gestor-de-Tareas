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

    TaskId id() {
        return id;
    }

    void describeIfPendingDueOn(Day day, TaskListing listing) {
        if (status == Status.PENDING && deadline.equals(Deadline.on(day))) {
            describeTo(listing);
        }
    }

    void describeTo(TaskListing listing) {
        listing.task(id, description, status, deadline);
    }
}
