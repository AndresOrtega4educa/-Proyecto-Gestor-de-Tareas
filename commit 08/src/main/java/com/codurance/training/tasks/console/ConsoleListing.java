package com.codurance.training.tasks.console;

import com.codurance.training.tasks.domain.Deadline;
import com.codurance.training.tasks.domain.Description;
import com.codurance.training.tasks.domain.SectionTitle;
import com.codurance.training.tasks.domain.Status;
import com.codurance.training.tasks.domain.TaskId;
import com.codurance.training.tasks.domain.TaskListing;
import java.io.PrintWriter;

final class ConsoleListing implements TaskListing {
    private final PrintWriter out;

    ConsoleListing(PrintWriter out) {
        this.out = out;
    }

    @Override
    public void beginSection(SectionTitle title) {
        out.println(title);
    }

    @Override
    public void task(TaskId id, Description description, Status status, Deadline deadline) {
        String due = deadline.toString().isEmpty() ? "" : " (due " + deadline + ")";
        out.printf("    [%c] %s: %s%s%n", (status == Status.DONE ? 'x' : ' '), id, description, due);
    }

    @Override
    public void endSection() {
        out.println();
    }
}
