package com.codurance.training.tasks.domain;

public final class TaskId {
    private final long value;

    public TaskId(long value) {
        this.value = value;
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof TaskId)) {
            return false;
        }
        return value == ((TaskId) other).value;
    }

    @Override
    public int hashCode() {
        return Long.hashCode(value);
    }

    @Override
    public String toString() {
        return String.valueOf(value);
    }
}
