package com.codurance.training.tasks.domain;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.TreeMap;
import java.util.function.Consumer;
import java.util.function.Function;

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
        project.addTask(nextFreeId(), description, currentDay.today());
    }

    public void addTaskWithId(ProjectName name, Description description, TaskId id) {
        Project project = projectNamed(name);
        if (findTask(id).isPresent()) {
            throw new DuplicateTaskIdException(id);
        }
        project.addTask(id, description, currentDay.today());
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

    public void viewDueToday(TaskListing listing) {
        Day today = currentDay.today();
        listing.beginSection(today.asTitle());
        for (Project project : projects.values()) {
            project.describePendingDueOn(today, listing);
        }
        listing.endSection();
    }

    public void viewByProject(TaskListing listing) {
        for (Project project : projects.values()) {
            project.describeTo(listing);
        }
    }

    public void viewByCreationDate(TaskListing listing) {
        viewGroupedBy(Task::createdOn, Day::asTitle, listing);
    }

    public void viewByDeadline(TaskListing listing) {
        viewGroupedBy(Task::deadline, Deadline::asTitle, listing);
    }

    /**
     * Agrupa todas las tareas por la clave indicada (en orden ascendente) y las muestra
     * como secciones. Sólo recibe funciones: no expone colecciones.
     */
    private <K extends Comparable<K>> void viewGroupedBy(
            Function<Task, K> groupKey, Function<K, SectionTitle> titleOf, TaskListing listing) {
        Map<K, List<Task>> groups = new TreeMap<>();
        forEachTask(task -> groups.computeIfAbsent(groupKey.apply(task), key -> new ArrayList<>()).add(task));
        for (Map.Entry<K, List<Task>> group : groups.entrySet()) {
            listing.beginSection(titleOf.apply(group.getKey()));
            for (Task task : group.getValue()) {
                task.describeTo(listing);
            }
            listing.endSection();
        }
    }

    private void forEachTask(Consumer<Task> action) {
        for (Project project : projects.values()) {
            project.forEachTask(action);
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
