package com.codurance.training.tasks.domain;

public final class SectionTitle {
    private final String text;

    public SectionTitle(String text) {
        this.text = text;
    }

    @Override
    public String toString() {
        return text;
    }
}
