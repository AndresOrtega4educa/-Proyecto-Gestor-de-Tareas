package com.codurance.training.tasks.domain;

import org.junit.Test;

import static org.junit.Assert.fail;

public final class TaskIdTest {
    @Test
    public void accepts_letters_and_digits() {
        new TaskId("1");
        new TaskId("A1");
        new TaskId("donuts");
    }

    @Test
    public void rejects_whitespace() {
        assertRejected("a b");
        assertRejected(" a");
        assertRejected("a ");
    }

    @Test
    public void rejects_special_characters() {
        assertRejected("a-b");
        assertRejected("a_b");
        assertRejected("a#");
        assertRejected("a/b");
    }

    @Test
    public void rejects_an_empty_id() {
        assertRejected("");
    }

    private static void assertRejected(String value) {
        try {
            new TaskId(value);
            fail("Expected \"" + value + "\" to be rejected");
        } catch (InvalidTaskIdException expected) {
            // esperado
        }
    }
}
