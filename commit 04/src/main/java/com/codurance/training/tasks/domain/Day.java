package com.codurance.training.tasks.domain;

import java.time.LocalDate;

public final class Day {
    private final LocalDate date;

    public Day(LocalDate date) {
        this.date = date;
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof Day)) {
            return false;
        }
        return date.equals(((Day) other).date);
    }

    @Override
    public int hashCode() {
        return date.hashCode();
    }

    @Override
    public String toString() {
        return date.toString();
    }
}
