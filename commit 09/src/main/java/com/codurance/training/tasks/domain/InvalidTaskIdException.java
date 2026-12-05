package com.codurance.training.tasks.domain;

public final class InvalidTaskIdException extends RuntimeException {
    public InvalidTaskIdException() {
        super("Invalid task ID");
    }
}
