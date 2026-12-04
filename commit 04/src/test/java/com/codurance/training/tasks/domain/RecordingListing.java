package com.codurance.training.tasks.domain;

import java.util.ArrayList;
import java.util.List;

final class RecordingListing implements TaskListing {
    private final List<String> entries = new ArrayList<>();

    @Override
    public void beginProject(ProjectName name) {
        entries.add("project " + name);
    }

    @Override
    public void task(TaskId id, Description description, Status status, Deadline deadline) {
        String due = deadline.isSet() ? " due " + deadline : "";
        entries.add("task " + id + " " + description + " " + status + due);
    }

    @Override
    public void endProject() {
        entries.add("end");
    }

    List<String> entries() {
        return entries;
    }
}
