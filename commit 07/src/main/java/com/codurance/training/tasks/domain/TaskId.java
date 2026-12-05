package com.codurance.training.tasks.domain;

import java.util.regex.Pattern;

public final class TaskId {
    private static final Pattern VALID_FORMAT = Pattern.compile("[A-Za-z0-9]+");

    private final String value;

    public TaskId(String value) {
        if (value == null || !VALID_FORMAT.matcher(value).matches()) {
            throw new InvalidTaskIdException(value);
        }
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
        return value.equals(((TaskId) other).value);
    }

    @Override
    public int hashCode() {
        return value.hashCode();
    }

    @Override
    public String toString() {
        return value;
    }
}
