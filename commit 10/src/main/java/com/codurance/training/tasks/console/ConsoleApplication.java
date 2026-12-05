package com.codurance.training.tasks.console;

import com.codurance.training.tasks.domain.CurrentDay;
import com.codurance.training.tasks.domain.Day;
import com.codurance.training.tasks.domain.Deadline;
import com.codurance.training.tasks.domain.Description;
import com.codurance.training.tasks.domain.DuplicateTaskIdException;
import com.codurance.training.tasks.domain.InvalidTaskIdException;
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
    private static final String CUSTOM_ID_MARKER = " --id ";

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
            case "view":
                view(commandRest.length > 1 ? commandRest[1] : "");
                break;
            case "today":
                taskList.viewDueToday(listing);
                break;
            case "add":
                add(commandRest[1]);
                break;
            case "check":
                attempt(() -> taskList.check(parseId(commandRest[1])));
                break;
            case "uncheck":
                attempt(() -> taskList.uncheck(parseId(commandRest[1])));
                break;
            case "deadline":
                deadline(commandRest[1]);
                break;
            case "delete":
                attempt(() -> taskList.delete(parseId(commandRest[1])));
                break;
            case "help":
                help();
                break;
            default:
                error(command);
                break;
        }
    }

    private void view(String arguments) {
        switch (arguments) {
            case "by project":
                taskList.viewByProject(listing);
                break;
            case "by date":
                taskList.viewByCreationDate(listing);
                break;
            case "by deadline":
                taskList.viewByDeadline(listing);
                break;
            default:
                out.printf("I don't know what the view \"%s\" is.", arguments);
                out.println();
                break;
        }
    }

    private void add(String commandLine) {
        String[] subcommandRest = commandLine.split(" ", 2);
        String subcommand = subcommandRest[0];
        if (subcommand.equals("project")) {
            attempt(() -> taskList.addProject(new ProjectName(subcommandRest[1])));
        } else if (subcommand.equals("task")) {
            addTask(subcommandRest[1]);
        }
    }

    private void addTask(String projectAndRest) {
        String[] projectTask = projectAndRest.split(" ", 2);
        ProjectName project = new ProjectName(projectTask[0]);
        String descriptionAndId = projectTask[1];
        int idMarker = descriptionAndId.lastIndexOf(CUSTOM_ID_MARKER);
        if (idMarker < 0) {
            attempt(() -> taskList.addTask(project, new Description(descriptionAndId)));
        } else {
            String description = descriptionAndId.substring(0, idMarker);
            String idText = descriptionAndId.substring(idMarker + CUSTOM_ID_MARKER.length());
            attempt(() -> taskList.addTaskWithId(project, new Description(description), parseId(idText)));
        }
    }

    private void deadline(String arguments) {
        String[] idAndDate = arguments.split(" ", 2);
        String dateText = idAndDate.length == 2 ? idAndDate[1] : "";
        Deadline deadline;
        try {
            deadline = Deadline.on(new Day(LocalDate.parse(dateText)));
        } catch (DateTimeParseException e) {
            out.printf("Invalid date \"%s\". Use the format yyyy-MM-dd.", dateText);
            out.println();
            return;
        }
        attempt(() -> taskList.setDeadline(parseId(idAndDate[0]), deadline));
    }

    private static TaskId parseId(String idText) {
        try {
            return new TaskId(idText);
        } catch (InvalidTaskIdException e) {
            throw new InvalidIdArgument(idText);
        }
    }

    /**
     * Ejecuta un comando del dominio y traduce sus errores a mensajes para el usuario.
     */
    private void attempt(Runnable command) {
        try {
            command.run();
        } catch (UnknownProjectException e) {
            out.printf("Could not find a project with the name \"%s\".", e.projectName());
            out.println();
        } catch (UnknownTaskException e) {
            out.printf("Could not find a task with an ID of %s.", e.taskId());
            out.println();
        } catch (DuplicateTaskIdException e) {
            out.printf("A task with the ID \"%s\" already exists.", e.taskId());
            out.println();
        } catch (InvalidIdArgument e) {
            out.printf("Invalid task ID \"%s\". Use only letters and digits.", e.text());
            out.println();
        }
    }

    private void help() {
        out.println("Commands:");
        out.println("  view by project");
        out.println("  view by date");
        out.println("  view by deadline");
        out.println("  today");
        out.println("  add project <project name>");
        out.println("  add task <project name> <task description> [--id <task ID>]");
        out.println("  check <task ID>");
        out.println("  uncheck <task ID>");
        out.println("  deadline <task ID> <date yyyy-MM-dd>");
        out.println("  delete <task ID>");
        out.println();
    }

    private void error(String command) {
        out.printf("I don't know what the command \"%s\" is.", command);
        out.println();
    }
}
