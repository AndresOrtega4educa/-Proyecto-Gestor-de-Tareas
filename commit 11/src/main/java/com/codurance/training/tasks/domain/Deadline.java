package com.codurance.training.tasks.domain;

import java.util.Optional;

public final class Deadline implements Comparable<Deadline> {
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

    SectionTitle asTitle() {
        return day.map(Day::asTitle).orElse(new SectionTitle("No deadline"));
    }

    /**
     * Las tareas con fecha límite van antes que las que no tienen.
     */
    @Override
    public int compareTo(Deadline other) {
        if (day.isPresent() && other.day.isPresent()) {
            return day.get().compareTo(other.day.get());
        }
        if (day.isPresent()) {
            return -1;
        }
        if (other.day.isPresent()) {
            return 1;
        }
        return 0;
    }

    /**
     * Texto de la fecha límite en formato yyyy-MM-dd, o vacío si no tiene.
     */
    @Override
    public String toString() {
        return day.map(Day::toString).orElse("");
    }
}
