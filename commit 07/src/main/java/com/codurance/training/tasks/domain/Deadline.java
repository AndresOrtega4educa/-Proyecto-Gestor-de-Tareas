package com.codurance.training.tasks.domain;

import java.util.Optional;

public final class Deadline {
    private final Optional<Day> day;

    private Deadline(Optional<Day> day) {
        this.day = day;
    }

    public static Deadline none() {
        return new Deadline(Optional.empty());
    }

    public static Deadline on(Day day) {
        return new Deadline(Optional.of(day));
    }

    public boolean isSet() {
        return day.isPresent();
    }

    boolean isOn(Day other) {
        return day.isPresent() && day.get().equals(other);
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof Deadline)) {
            return false;
        }
        return day.equals(((Deadline) other).day);
    }

    @Override
    public int hashCode() {
        return day.hashCode();
    }

    @Override
    public String toString() {
        return day.map(Day::toString).orElse("");
    }
}
