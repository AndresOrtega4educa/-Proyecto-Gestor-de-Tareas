package com.codurance.training.tasks;

import com.codurance.training.tasks.console.ConsoleApplication;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.PrintWriter;

public final class Application {
    public static void main(String[] args) {
        new ConsoleApplication(
            new BufferedReader(new InputStreamReader(System.in)),
            new PrintWriter(System.out)).run();
    }
}
