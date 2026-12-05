package com.codurance.training.tasks.domain;

public final class ProjectName {
    private final String value;

    public ProjectName(String value) {
        this.value = value;
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof ProjectName)) {
            return false;
        }
        return value.equals(((ProjectName) other).value);
    }

    @Override
    public int hashCode() {
        return value.hashCode();
    }

    SectionTitle asTitle() {
        return new SectionTitle(value);
    }

    @Override
    public String toString() {
        return value;
    }
}
