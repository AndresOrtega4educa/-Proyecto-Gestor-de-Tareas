package com.codurance.training.tasks.domain;

import org.junit.Test;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.contains;

public final class TaskListTest {
    private final TaskList taskList = new TaskList();

    @Test
    public void a_new_task_is_pending() {
        taskList.addProject(new ProjectName("Home"));
        taskList.addTask(new ProjectName("Home"), new Description("Water the plants"));

        assertThat(listing(), contains(
            "project Home",
            "task 1 Water the plants PENDING",
            "end"));
    }

    @Test
    public void a_task_can_be_checked_and_unchecked() {
        taskList.addProject(new ProjectName("Home"));
        taskList.addTask(new ProjectName("Home"), new Description("Water the plants"));

        taskList.check(new TaskId(1));
        assertThat(listing(), contains("project Home", "task 1 Water the plants DONE", "end"));

        taskList.uncheck(new TaskId(1));
        assertThat(listing(), contains("project Home", "task 1 Water the plants PENDING", "end"));
    }

    @Test
    public void projects_are_listed_in_the_order_they_were_added() {
        taskList.addProject(new ProjectName("Work"));
        taskList.addProject(new ProjectName("Home"));

        assertThat(listing(), contains("project Work", "end", "project Home", "end"));
    }

    @Test(expected = UnknownProjectException.class)
    public void adding_a_task_to_an_unknown_project_is_rejected() {
        taskList.addTask(new ProjectName("Nope"), new Description("Do it"));
    }

    @Test(expected = UnknownTaskException.class)
    public void checking_an_unknown_task_is_rejected() {
        taskList.check(new TaskId(99));
    }

    private java.util.List<String> listing() {
        RecordingListing listing = new RecordingListing();
        taskList.showByProject(listing);
        return listing.entries();
    }
}
