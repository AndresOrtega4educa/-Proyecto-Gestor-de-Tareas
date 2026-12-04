package com.codurance.training.tasks;

import com.codurance.training.tasks.console.ConsoleApplication;
import com.codurance.training.tasks.domain.CurrentDay;
import com.codurance.training.tasks.domain.Day;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.time.LocalDate;

public final class Application {
    public static void main(String[] args) {
        CurrentDay systemClock = () -> new Day(LocalDate.now());
        new ConsoleApplication(
            new BufferedReader(new InputStreamReader(System.in)),
            new PrintWriter(System.out),
            systemClock).run();
    }
}
