package com.codurance.training.tasks.domain;

public final class UnknownProjectException extends RuntimeException {
    private final ProjectName name;

    public UnknownProjectException(ProjectName name) {
        super("Unknown project: " + name);
        this.name = name;
    }

    public ProjectName projectName() {
        return name;
    }
}
