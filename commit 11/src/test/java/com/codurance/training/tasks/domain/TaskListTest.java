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

        taskList.check(new TaskId("1"));
        assertThat(listing(), contains("section Home", "task 1 Water the plants DONE", "end"));

        taskList.uncheck(new TaskId("1"));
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

        taskList.setDeadline(new TaskId("1"), Deadline.on(new Day(LocalDate.of(2026, 12, 10))));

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
        taskList.check(new TaskId("99"));
    }

    @Test
    public void viewing_today_lists_only_pending_tasks_due_today() {
        taskList.addProject(new ProjectName("Work"));
        taskList.addTask(new ProjectName("Work"), new Description("Send invoice"));
        taskList.addTask(new ProjectName("Work"), new Description("Call bank"));
        taskList.addTask(new ProjectName("Work"), new Description("Book flights"));
        taskList.setDeadline(new TaskId("1"), Deadline.on(TODAY));
        taskList.setDeadline(new TaskId("2"), Deadline.on(new Day(LocalDate.of(2026, 12, 4))));
        taskList.setDeadline(new TaskId("3"), Deadline.on(TODAY));
        taskList.check(new TaskId("3"));

        RecordingListing listing = new RecordingListing();
        taskList.viewDueToday(listing);

        assertThat(listing.entries(), contains(
            "section 2026-12-03",
            "task 1 Send invoice PENDING due 2026-12-03",
            "end"));
    }

    @Test
    public void a_task_can_be_added_with_a_custom_id() {
        taskList.addProject(new ProjectName("Secrets"));
        taskList.addTaskWithId(new ProjectName("Secrets"), new Description("Eat more donuts"), new TaskId("donuts"));

        taskList.check(new TaskId("donuts"));

        assertThat(listing(), contains("section Secrets", "task donuts Eat more donuts DONE", "end"));
    }

    @Test
    public void generated_ids_skip_the_custom_ids_already_taken() {
        taskList.addProject(new ProjectName("Home"));
        taskList.addTaskWithId(new ProjectName("Home"), new Description("Water the plants"), new TaskId("2"));
        taskList.addTask(new ProjectName("Home"), new Description("Feed the cat"));
        taskList.addTask(new ProjectName("Home"), new Description("Take out the trash"));

        assertThat(listing(), contains(
            "section Home",
            "task 2 Water the plants PENDING",
            "task 1 Feed the cat PENDING",
            "task 3 Take out the trash PENDING",
            "end"));
    }

    @Test(expected = DuplicateTaskIdException.class)
    public void a_custom_id_cannot_be_used_twice() {
        taskList.addProject(new ProjectName("Home"));
        taskList.addTaskWithId(new ProjectName("Home"), new Description("Water the plants"), new TaskId("x"));
        taskList.addTaskWithId(new ProjectName("Home"), new Description("Feed the cat"), new TaskId("x"));
    }

    @Test
    public void a_deleted_task_is_no_longer_listed() {
        taskList.addProject(new ProjectName("Home"));
        taskList.addTask(new ProjectName("Home"), new Description("Water the plants"));
        taskList.addTask(new ProjectName("Home"), new Description("Feed the cat"));

        taskList.delete(new TaskId("1"));

        assertThat(listing(), contains("section Home", "task 2 Feed the cat PENDING", "end"));
    }

    @Test(expected = UnknownTaskException.class)
    public void deleting_an_unknown_task_is_rejected() {
        taskList.delete(new TaskId("99"));
    }

    @Test
    public void tasks_are_grouped_by_creation_day_in_ascending_order() {
        Day[] today = {new Day(LocalDate.of(2026, 12, 3))};
        TaskList list = new TaskList(() -> today[0]);
        list.addProject(new ProjectName("Home"));
        list.addTask(new ProjectName("Home"), new Description("Feed the cat"));
        today[0] = new Day(LocalDate.of(2026, 12, 1));
        list.addTask(new ProjectName("Home"), new Description("Water the plants"));

        RecordingListing listing = new RecordingListing();
        list.viewByCreationDate(listing);

        assertThat(listing.entries(), contains(
            "section 2026-12-01",
            "task 2 Water the plants PENDING",
            "end",
            "section 2026-12-03",
            "task 1 Feed the cat PENDING",
            "end"));
    }

    @Test
    public void tasks_are_grouped_by_deadline_and_undated_tasks_go_last() {
        taskList.addProject(new ProjectName("Home"));
        taskList.addTask(new ProjectName("Home"), new Description("Feed the cat"));
        taskList.addTask(new ProjectName("Home"), new Description("Water the plants"));
        taskList.addTask(new ProjectName("Home"), new Description("Pay rent"));
        taskList.setDeadline(new TaskId("2"), Deadline.on(new Day(LocalDate.of(2026, 12, 10))));
        taskList.setDeadline(new TaskId("3"), Deadline.on(new Day(LocalDate.of(2026, 12, 5))));

        RecordingListing listing = new RecordingListing();
        taskList.viewByDeadline(listing);

        assertThat(listing.entries(), contains(
            "section 2026-12-05",
            "task 3 Pay rent PENDING due 2026-12-05",
            "end",
            "section 2026-12-10",
            "task 2 Water the plants PENDING due 2026-12-10",
            "end",
            "section No deadline",
            "task 1 Feed the cat PENDING",
            "end"));
    }

    private List<String> listing() {
        RecordingListing listing = new RecordingListing();
        taskList.viewByProject(listing);
        return listing.entries();
    }
}
