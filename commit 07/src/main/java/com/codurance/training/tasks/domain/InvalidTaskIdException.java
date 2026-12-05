package com.codurance.training.tasks.domain;

public final class InvalidTaskIdException extends RuntimeException {
    private final String value;

    public InvalidTaskIdException(String value) {
        super("Invalid task ID: " + value);
        this.value = value;
    }

    public String value() {
        return value;
    }
}
