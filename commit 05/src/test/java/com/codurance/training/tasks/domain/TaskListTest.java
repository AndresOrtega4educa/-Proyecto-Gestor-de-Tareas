package com.codurance.training.tasks.domain;

import java.time.LocalDate;
import java.util.List;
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
            "section Home",
            "task 1 Water the plants PENDING",
            "end"));
    }

    @Test
    public void a_task_can_be_checked_and_unchecked() {
        taskList.addProject(new ProjectName("Home"));
        taskList.addTask(new ProjectName("Home"), new Description("Water the plants"));

        taskList.check(new TaskId(1));
        assertThat(listing(), contains("section Home", "task 1 Water the plants DONE", "end"));

        taskList.uncheck(new TaskId(1));
        assertThat(listing(), contains("section Home", "task 1 Water the plants PENDING", "end"));
    }

    @Test
    public void projects_are_listed_in_the_order_they_were_added() {
        taskList.addProject(new ProjectName("Work"));
        taskList.addProject(new ProjectName("Home"));

        assertThat(listing(), contains("section Work", "end", "section Home", "end"));
    }

    @Test
    public void a_task_shows_its_deadline_when_it_has_one() {
        taskList.addProject(new ProjectName("Home"));
        taskList.addTask(new ProjectName("Home"), new Description("Water the plants"));

        taskList.setDeadline(new TaskId(1), Deadline.on(new Day(LocalDate.of(2026, 12, 10))));

        assertThat(listing(), contains(
            "section Home",
            "task 1 Water the plants PENDING due 2026-12-10",
            "end"));
    }

    @Test(expected = UnknownProjectException.class)
    public void adding_a_task_to_an_unknown_project_is_rejected() {
        taskList.addTask(new ProjectName("Nope"), new Description("Do it"));
    }

    @Test(expected = UnknownTaskException.class)
    public void checking_an_unknown_task_is_rejected() {
        taskList.check(new TaskId(99));
    }

    private List<String> listing() {
        RecordingListing listing = new RecordingListing();
        taskList.showByProject(listing);
        return listing.entries();
    }
}
