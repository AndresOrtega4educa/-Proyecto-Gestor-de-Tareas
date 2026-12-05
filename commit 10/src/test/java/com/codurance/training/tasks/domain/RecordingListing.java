package com.codurance.training.tasks.domain;

import java.util.ArrayList;
import java.util.List;

final class RecordingListing implements TaskListing {
    private final List<String> entries = new ArrayList<>();

    @Override
    public void beginSection(SectionTitle title) {
        entries.add("section " + title);
    }

    @Override
    public void task(TaskId id, Description description, Status status, Deadline deadline) {
        String due = deadline.toString().isEmpty() ? "" : " due " + deadline;
        entries.add("task " + id + " " + description + " " + status + due);
    }

    @Override
    public void endSection() {
        entries.add("end");
    }

    List<String> entries() {
        return entries;
    }
}
