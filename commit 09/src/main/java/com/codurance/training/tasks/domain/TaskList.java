package com.codurance.training.tasks.domain;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public final class TaskList {
    private final Map<ProjectName, Project> projects = new LinkedHashMap<>();
    private final CurrentDay currentDay;
    private long lastId = 0;

    public TaskList(CurrentDay currentDay) {
        this.currentDay = currentDay;
    }

    public void addProject(ProjectName name) {
        projects.put(name, new Project(name));
    }

    public void addTask(ProjectName name, Description description) {
        Project project = projectNamed(name);
        project.addTask(nextFreeId(), description);
    }

    public void addTaskWithId(ProjectName name, Description description, TaskId id) {
        Project project = projectNamed(name);
        if (findTask(id).isPresent()) {
            throw new DuplicateTaskIdException(id);
        }
        project.addTask(id, description);
    }

    public void check(TaskId id) {
        taskWith(id).markDone();
    }

    public void uncheck(TaskId id) {
        taskWith(id).markPending();
    }

    public void delete(TaskId id) {
        projectWith(id).removeTask(id);
    }

    public void setDeadline(TaskId id, Deadline deadline) {
        taskWith(id).setDeadline(deadline);
    }

    public void showDueToday(TaskListing listing) {
        Day today = currentDay.today();
        listing.beginSection(today.asTitle());
        for (Project project : projects.values()) {
            project.describePendingDueOn(today, listing);
        }
        listing.endSection();
    }

    public void showByProject(TaskListing listing) {
        for (Project project : projects.values()) {
            project.describeTo(listing);
        }
    }

    private Project projectNamed(ProjectName name) {
        Project project = projects.get(name);
        if (project == null) {
            throw new UnknownProjectException(name);
        }
        return project;
    }

    private Project projectWith(TaskId id) {
        for (Project project : projects.values()) {
            if (project.findTask(id).isPresent()) {
                return project;
            }
        }
        throw new UnknownTaskException(id);
    }

    private Task taskWith(TaskId id) {
        return findTask(id).orElseThrow(() -> new UnknownTaskException(id));
    }

    private Optional<Task> findTask(TaskId id) {
        for (Project project : projects.values()) {
            Optional<Task> task = project.findTask(id);
            if (task.isPresent()) {
                return task;
            }
        }
        return Optional.empty();
    }

    private TaskId nextFreeId() {
        TaskId id;
        do {
            lastId++;
            id = new TaskId(String.valueOf(lastId));
        } while (findTask(id).isPresent());
        return id;
    }
}
