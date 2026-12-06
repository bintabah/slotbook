package com.slotbook.closure;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.LocalDate;

import org.junit.jupiter.api.Test;

class ClosurePeriodTest {

    // Closed from December 24 to December 26, both included
    private static final ClosurePeriod HOLIDAYS = new ClosurePeriod(
            LocalDate.of(2026, 12, 24), LocalDate.of(2026, 12, 26), "Christmas holidays");

    @Test
    void dayBeforeTheClosureIsNotCovered() {
        assertThat(HOLIDAYS.covers(LocalDate.of(2026, 12, 23))).isFalse();
    }

    @Test
    void firstDayIsCovered() {
        assertThat(HOLIDAYS.covers(LocalDate.of(2026, 12, 24))).isTrue();
    }

    @Test
    void dayInTheMiddleIsCovered() {
        assertThat(HOLIDAYS.covers(LocalDate.of(2026, 12, 25))).isTrue();
    }

    @Test
    void lastDayIsCovered() {
        assertThat(HOLIDAYS.covers(LocalDate.of(2026, 12, 26))).isTrue();
    }

    @Test
    void dayAfterTheClosureIsNotCovered() {
        assertThat(HOLIDAYS.covers(LocalDate.of(2026, 12, 27))).isFalse();
    }

    @Test
    void singleDayClosureIsAllowed() {
        LocalDate christmas = LocalDate.of(2026, 12, 25);
        ClosurePeriod closure = new ClosurePeriod(christmas, christmas, "Christmas");

        assertThat(closure.covers(christmas)).isTrue();
    }

    @Test
    void endBeforeStartIsRejected() {
        assertThatThrownBy(() -> new ClosurePeriod(
                LocalDate.of(2026, 12, 26), LocalDate.of(2026, 12, 24), "Wrong order"))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void blankReasonIsRejected() {
        assertThatThrownBy(() -> new ClosurePeriod(
                LocalDate.of(2026, 12, 24), LocalDate.of(2026, 12, 26), " "))
                .isInstanceOf(IllegalArgumentException.class);
    }
}
