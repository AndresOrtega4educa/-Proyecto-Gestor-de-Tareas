package com.codurance.training.tasks.console;

import com.codurance.training.tasks.domain.Day;
import com.codurance.training.tasks.domain.Deadline;
import com.codurance.training.tasks.domain.CurrentDay;
import com.codurance.training.tasks.domain.Description;
import com.codurance.training.tasks.domain.ProjectName;
import com.codurance.training.tasks.domain.TaskId;
import com.codurance.training.tasks.domain.TaskList;
import com.codurance.training.tasks.domain.UnknownProjectException;
import com.codurance.training.tasks.domain.UnknownTaskException;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.PrintWriter;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;

public final class ConsoleApplication {
    private static final String QUIT = "quit";

    private final BufferedReader in;
    private final PrintWriter out;
    private final ConsoleListing listing;
    private final TaskList taskList;

    public ConsoleApplication(BufferedReader in, PrintWriter out, CurrentDay currentDay) {
        this.in = in;
        this.out = out;
        this.listing = new ConsoleListing(out);
        this.taskList = new TaskList(currentDay);
    }

    public void run() {
        while (true) {
            out.print("> ");
            out.flush();
            String command;
            try {
                command = in.readLine();
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
            if (command.equals(QUIT)) {
                break;
            }
            execute(command);
        }
        out.flush();
    }

    private void execute(String commandLine) {
        String[] commandRest = commandLine.split(" ", 2);
        String command = commandRest[0];
        switch (command) {
            case "show":
                taskList.showByProject(listing);
                break;
            case "today":
                taskList.showDueToday(listing);
                break;
            case "add":
                add(commandRest[1]);
                break;
            case "check":
                check(commandRest[1]);
                break;
            case "uncheck":
                uncheck(commandRest[1]);
                break;
            case "deadline":
                deadline(commandRest[1]);
                break;
            case "help":
                help();
                break;
            default:
                error(command);
                break;
        }
    }

    private void add(String commandLine) {
        String[] subcommandRest = commandLine.split(" ", 2);
        String subcommand = subcommandRest[0];
        if (subcommand.equals("project")) {
            taskList.addProject(new ProjectName(subcommandRest[1]));
        } else if (subcommand.equals("task")) {
            String[] projectTask = subcommandRest[1].split(" ", 2);
            addTask(projectTask[0], projectTask[1]);
        }
    }

    private void addTask(String project, String description) {
        try {
            taskList.addTask(new ProjectName(project), new Description(description));
        } catch (UnknownProjectException e) {
            out.printf("Could not find a project with the name \"%s\".", e.projectName());
            out.println();
        }
    }

    private void check(String idString) {
        try {
            taskList.check(parseId(idString));
        } catch (UnknownTaskException e) {
            reportUnknownTask(e);
        }
    }

    private void uncheck(String idString) {
        try {
            taskList.uncheck(parseId(idString));
        } catch (UnknownTaskException e) {
            reportUnknownTask(e);
        }
    }

    private void deadline(String arguments) {
        String[] idAndDate = arguments.split(" ", 2);
        String dateText = idAndDate.length == 2 ? idAndDate[1] : "";
        try {
            Day day = new Day(LocalDate.parse(dateText));
            taskList.setDeadline(parseId(idAndDate[0]), Deadline.on(day));
        } catch (DateTimeParseException e) {
            out.printf("Invalid date \"%s\". Use the format yyyy-MM-dd.", dateText);
            out.println();
        } catch (UnknownTaskException e) {
            reportUnknownTask(e);
        }
    }

    private static TaskId parseId(String idString) {
        return new TaskId(Long.parseLong(idString));
    }

    private void reportUnknownTask(UnknownTaskException e) {
        out.printf("Could not find a task with an ID of %s.", e.taskId());
        out.println();
    }

    private void help() {
        out.println("Commands:");
        out.println("  show");
        out.println("  today");
        out.println("  add project <project name>");
        out.println("  add task <project name> <task description>");
        out.println("  check <task ID>");
        out.println("  uncheck <task ID>");
        out.println("  deadline <task ID> <date yyyy-MM-dd>");
        out.println();
    }

    private void error(String command) {
        out.printf("I don't know what the command \"%s\" is.", command);
        out.println();
    }
}
