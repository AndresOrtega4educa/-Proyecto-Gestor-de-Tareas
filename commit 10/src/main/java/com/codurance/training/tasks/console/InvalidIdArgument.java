package com.codurance.training.tasks.console;

/**
 * Error de entrada: el texto escrito por el usuario no es un ID válido.
 */
final class InvalidIdArgument extends RuntimeException {
    private final String text;

    InvalidIdArgument(String text) {
        super("Invalid task ID: " + text);
        this.text = text;
    }

    String text() {
        return text;
    }
}
