package com.codurance.training.tasks.domain;

import java.time.LocalDate;
import org.junit.Test;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.is;

public final class DeadlineTest {
    @Test
    public void a_task_has_no_deadline_by_default() {
        assertThat(Deadline.none().isSet(), is(false));
    }

    @Test
    public void a_deadline_is_on_its_own_day_only() {
        Deadline deadline = Deadline.on(new Day(LocalDate.of(2026, 12, 10)));

        assertThat(deadline.isOn(new Day(LocalDate.of(2026, 12, 10))), is(true));
        assertThat(deadline.isOn(new Day(LocalDate.of(2026, 12, 11))), is(false));
        assertThat(Deadline.none().isOn(new Day(LocalDate.of(2026, 12, 10))), is(false));
    }

    @Test
    public void a_deadline_on_a_day_is_set_and_shown_in_iso_format() {
        Deadline deadline = Deadline.on(new Day(LocalDate.of(2026, 12, 10)));

        assertThat(deadline.isSet(), is(true));
        assertThat(deadline.toString(), is("2026-12-10"));
    }
}
