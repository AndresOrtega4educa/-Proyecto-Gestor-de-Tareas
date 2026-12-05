package com.codurance.training.tasks.domain;

import java.time.LocalDate;
import org.junit.Test;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.is;

public final class DeadlineTest {
    @Test
    public void a_task_has_no_deadline_by_default() {
        assertThat(Deadline.none().toString(), is(""));
    }

    @Test
    public void a_deadline_is_equal_only_to_the_same_day() {
        Deadline deadline = Deadline.on(new Day(LocalDate.of(2026, 12, 10)));

        assertThat(deadline.equals(Deadline.on(new Day(LocalDate.of(2026, 12, 10)))), is(true));
        assertThat(deadline.equals(Deadline.on(new Day(LocalDate.of(2026, 12, 11)))), is(false));
        assertThat(deadline.equals(Deadline.none()), is(false));
    }

    @Test
    public void a_deadline_on_a_day_is_set_and_shown_in_iso_format() {
        Deadline deadline = Deadline.on(new Day(LocalDate.of(2026, 12, 10)));

        assertThat(deadline.toString(), is("2026-12-10"));
    }
}
