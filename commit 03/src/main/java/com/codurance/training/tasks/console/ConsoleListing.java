package com.codurance.training.tasks.console;

import com.codurance.training.tasks.domain.Description;
import com.codurance.training.tasks.domain.ProjectName;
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
    public void beginProject(ProjectName name) {
        out.println(name);
    }

    @Override
    public void task(TaskId id, Description description, Status status) {
        out.printf("    [%c] %s: %s%n", (status == Status.DONE ? 'x' : ' '), id, description);
    }

    @Override
    public void endProject() {
        out.println();
    }
}
