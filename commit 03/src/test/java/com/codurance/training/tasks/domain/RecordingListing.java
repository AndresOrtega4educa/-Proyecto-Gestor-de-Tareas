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
    public void task(TaskId id, Description description, Status status) {
        entries.add("task " + id + " " + description + " " + status);
    }

    @Override
    public void endProject() {
        entries.add("end");
    }

    List<String> entries() {
        return entries;
    }
}
