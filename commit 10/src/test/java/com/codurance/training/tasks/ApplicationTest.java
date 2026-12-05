package com.codurance.training.tasks;

import java.io.BufferedReader;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import com.codurance.training.tasks.console.ConsoleApplication;
import com.codurance.training.tasks.domain.Day;
import org.junit.Test;

import static java.lang.System.lineSeparator;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.is;

public final class ApplicationTest {
    private static final String PROMPT = "> ";

    @Test
    public void quit_ends_the_session_after_the_first_prompt() {
        assertThat(run(), is(PROMPT));
    }

    @Test
    public void help_lists_the_available_commands() {
        assertThat(run("help"), is(PROMPT + lines(
            "Commands:",
            "  view by project",
            "  view by date",
            "  view by deadline",
            "  today",
            "  add project <project name>",
            "  add task <project name> <task description> [--id <task ID>]",
            "  check <task ID>",
            "  uncheck <task ID>",
            "  deadline <task ID> <date yyyy-MM-dd>",
            "  delete <task ID>",
            "") + PROMPT));
    }

    @Test
    public void view_by_project_prints_nothing_when_there_are_no_projects() {
        assertThat(run("view by project"), is(PROMPT + PROMPT));
    }

    @Test
    public void a_new_project_is_shown_without_tasks() {
        assertThat(run("add project Secrets", "view by project"), is(
            PROMPT + PROMPT + lines("Secrets", "") + PROMPT));
    }

    @Test
    public void a_task_is_added_to_a_project_as_not_done() {
        assertThat(run("add project Secrets", "add task Secrets Eat more donuts", "view by project"), is(
            PROMPT + PROMPT + PROMPT
                + lines("Secrets", "    [ ] 1: Eat more donuts", "")
                + PROMPT));
    }

    @Test
    public void a_task_can_be_checked() {
        assertThat(run("add project Secrets", "add task Secrets Eat more donuts", "check 1", "view by project"), is(
            PROMPT + PROMPT + PROMPT + PROMPT
                + lines("Secrets", "    [x] 1: Eat more donuts", "")
                + PROMPT));
    }

    @Test
    public void a_checked_task_can_be_unchecked() {
        assertThat(run("add project Secrets", "add task Secrets Eat more donuts",
                "check 1", "uncheck 1", "view by project"), is(
            PROMPT + PROMPT + PROMPT + PROMPT + PROMPT
                + lines("Secrets", "    [ ] 1: Eat more donuts", "")
                + PROMPT));
    }

    @Test
    public void projects_keep_their_insertion_order_and_ids_are_sequential_across_projects() {
        assertThat(run("add project Home", "add project Work",
                "add task Home Water the plants", "add task Work Write report", "view by project"), is(
            PROMPT + PROMPT + PROMPT + PROMPT + PROMPT
                + lines(
                    "Home", "    [ ] 1: Water the plants", "",
                    "Work", "    [ ] 2: Write report", "")
                + PROMPT));
    }

    @Test
    public void an_unknown_command_is_reported() {
        assertThat(run("foo"), is(PROMPT
            + lines("I don't know what the command \"foo\" is.")
            + PROMPT));
    }

    @Test
    public void adding_a_task_to_an_unknown_project_is_reported() {
        assertThat(run("add task Nope Do it"), is(PROMPT
            + lines("Could not find a project with the name \"Nope\".")
            + PROMPT));
    }

    @Test
    public void checking_an_unknown_task_is_reported() {
        assertThat(run("check 99"), is(PROMPT
            + lines("Could not find a task with an ID of 99.")
            + PROMPT));
    }

    @Test
    public void a_deadline_is_assigned_to_a_task_and_shown_with_it() {
        assertThat(run("add project Secrets", "add task Secrets Eat more donuts",
                "deadline 1 2026-12-10", "view by project"), is(
            PROMPT + PROMPT + PROMPT + PROMPT
                + lines("Secrets", "    [ ] 1: Eat more donuts (due 2026-12-10)", "")
                + PROMPT));
    }

    @Test
    public void a_new_deadline_replaces_the_previous_one() {
        assertThat(run("add project Secrets", "add task Secrets Eat more donuts",
                "deadline 1 2026-12-10", "deadline 1 2027-01-05", "view by project"), is(
            PROMPT + PROMPT + PROMPT + PROMPT + PROMPT
                + lines("Secrets", "    [ ] 1: Eat more donuts (due 2027-01-05)", "")
                + PROMPT));
    }

    @Test
    public void a_deadline_for_an_unknown_task_is_reported() {
        assertThat(run("deadline 99 2026-12-10"), is(PROMPT
            + lines("Could not find a task with an ID of 99.")
            + PROMPT));
    }

    @Test
    public void a_deadline_with_an_invalid_date_is_reported() {
        assertThat(run("add project Secrets", "add task Secrets Eat more donuts",
                "deadline 1 10/12/2026"), is(
            PROMPT + PROMPT + PROMPT
                + lines("Invalid date \"10/12/2026\". Use the format yyyy-MM-dd.")
                + PROMPT));
    }

    @Test
    public void a_task_can_be_added_with_a_custom_id_and_checked_with_it() {
        assertThat(run("add project Secrets", "add task Secrets Eat more donuts --id donuts",
                "check donuts", "view by project"), is(
            prompts(4)
                + lines("Secrets", "    [x] donuts: Eat more donuts", "")
                + PROMPT));
    }

    @Test
    public void generated_ids_skip_custom_ids_already_taken() {
        assertThat(run("add project Home", "add task Home Water the plants --id 2",
                "add task Home Feed the cat", "add task Home Take out the trash", "view by project"), is(
            prompts(5)
                + lines(
                    "Home",
                    "    [ ] 2: Water the plants",
                    "    [ ] 1: Feed the cat",
                    "    [ ] 3: Take out the trash",
                    "")
                + PROMPT));
    }

    @Test
    public void an_invalid_custom_id_is_reported() {
        assertThat(run("add project Secrets", "add task Secrets Eat --id bad-id"), is(
            prompts(2)
                + lines("Invalid task ID \"bad-id\". Use only letters and digits.")
                + PROMPT));
    }

    @Test
    public void an_invalid_id_in_a_command_is_reported() {
        assertThat(run("check a-b"), is(PROMPT
            + lines("Invalid task ID \"a-b\". Use only letters and digits.")
            + PROMPT));
    }

    @Test
    public void a_custom_id_that_is_already_taken_is_reported() {
        assertThat(run("add project Secrets", "add task Secrets Eat --id x",
                "add task Secrets Drink --id x"), is(
            prompts(3)
                + lines("A task with the ID \"x\" already exists.")
                + PROMPT));
    }

    @Test
    public void a_task_can_be_deleted() {
        assertThat(run("add project Secrets", "add task Secrets Eat more donuts",
                "add task Secrets Drink coffee", "delete 1", "view by project"), is(
            prompts(5)
                + lines("Secrets", "    [ ] 2: Drink coffee", "")
                + PROMPT));
    }

    @Test
    public void deleting_an_unknown_task_is_reported() {
        assertThat(run("delete 99"), is(PROMPT
            + lines("Could not find a task with an ID of 99.")
            + PROMPT));
    }

    /**
     * Ejecuta la aplicación con los comandos dados (seguidos de "quit") y el día fijado
     * a 2026-12-03, y devuelve todo lo que escribe por consola.
     */
    private String run(String... commands) {
        StringBuilder input = new StringBuilder();
        for (String command : commands) {
            input.append(command).append(lineSeparator());
        }
        input.append("quit").append(lineSeparator());

        BufferedReader in = new BufferedReader(new InputStreamReader(
            new ByteArrayInputStream(input.toString().getBytes(StandardCharsets.UTF_8)), StandardCharsets.UTF_8));
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        PrintWriter out = new PrintWriter(new OutputStreamWriter(output, StandardCharsets.UTF_8));

        new ConsoleApplication(in, out, () -> new Day(LocalDate.of(2026, 12, 3))).run();
        out.flush();

        return new String(output.toByteArray(), StandardCharsets.UTF_8);
    }

    private static String prompts(int count) {
        StringBuilder prompts = new StringBuilder();
        for (int i = 0; i < count; i++) {
            prompts.append(PROMPT);
        }
        return prompts.toString();
    }

    private static String lines(String... lines) {
        return String.join(lineSeparator(), lines) + lineSeparator();
    }
}
