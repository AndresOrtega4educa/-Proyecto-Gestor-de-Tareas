package com.codurance.training.tasks.domain;

import java.time.LocalDate;

public final class Day implements Comparable<Day> {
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

    SectionTitle asTitle() {
        return new SectionTitle(date.toString());
    }

    @Override
    public int compareTo(Day other) {
        return date.compareTo(other.date);
    }

    @Override
    public String toString() {
        return date.toString();
    }
}
