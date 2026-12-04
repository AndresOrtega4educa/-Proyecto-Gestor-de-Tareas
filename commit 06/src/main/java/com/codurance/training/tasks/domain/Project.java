package com.codurance.training.tasks.domain;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

final class Project {
    private final ProjectName name;
    private final List<Task> tasks = new ArrayList<>();

    Project(ProjectName name) {
        this.name = name;
    }

    void addTask(TaskId id, Description description) {
        tasks.add(new Task(id, description));
    }

    Optional<Task> findTask(TaskId id) {
        for (Task task : tasks) {
            if (task.hasId(id)) {
                return Optional.of(task);
            }
        }
        return Optional.empty();
    }

    void describePendingDueOn(Day day, TaskListing listing) {
        for (Task task : tasks) {
            if (task.isPendingDueOn(day)) {
                task.describeTo(listing);
            }
        }
    }

    void describeTo(TaskListing listing) {
        listing.beginSection(name.asTitle());
        for (Task task : tasks) {
            task.describeTo(listing);
        }
        listing.endSection();
    }
}
