package com.codurance.training.tasks.domain;

import java.time.LocalDate;
import java.util.List;
import org.junit.Test;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.contains;

public final class TaskListTest {
    private static final Day TODAY = new Day(LocalDate.of(2026, 12, 3));
    private final TaskList taskList = new TaskList(() -> TODAY);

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

    @Test
    public void showing_today_lists_only_pending_tasks_due_today() {
        taskList.addProject(new ProjectName("Work"));
        taskList.addTask(new ProjectName("Work"), new Description("Send invoice"));
        taskList.addTask(new ProjectName("Work"), new Description("Call bank"));
        taskList.addTask(new ProjectName("Work"), new Description("Book flights"));
        taskList.setDeadline(new TaskId(1), Deadline.on(TODAY));
        taskList.setDeadline(new TaskId(2), Deadline.on(new Day(LocalDate.of(2026, 12, 4))));
        taskList.setDeadline(new TaskId(3), Deadline.on(TODAY));
        taskList.check(new TaskId(3));

        RecordingListing listing = new RecordingListing();
        taskList.showDueToday(listing);

        assertThat(listing.entries(), contains(
            "section 2026-12-03",
            "task 1 Send invoice PENDING due 2026-12-03",
            "end"));
    }

    private List<String> listing() {
        RecordingListing listing = new RecordingListing();
        taskList.showByProject(listing);
        return listing.entries();
    }
}
