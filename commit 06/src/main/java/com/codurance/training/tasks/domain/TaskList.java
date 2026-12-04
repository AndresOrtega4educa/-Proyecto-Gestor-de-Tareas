package com.codurance.training.tasks.domain;

import java.util.LinkedHashMap;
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
        project.addTask(nextId(), description);
    }

    public void check(TaskId id) {
        taskWith(id).markDone();
    }

    public void uncheck(TaskId id) {
        taskWith(id).markPending();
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

    private Task taskWith(TaskId id) {
        for (Project project : projects.values()) {
            Optional<Task> task = project.findTask(id);
            if (task.isPresent()) {
                return task.get();
            }
        }
        throw new UnknownTaskException(id);
    }

    private TaskId nextId() {
        lastId++;
        return new TaskId(lastId);
    }
}
