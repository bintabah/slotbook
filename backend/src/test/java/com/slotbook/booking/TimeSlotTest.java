package com.slotbook.booking;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

import org.junit.jupiter.api.Test;

class TimeSlotTest {

    private static final LocalDate DAY = LocalDate.of(2026, 12, 3);

    // Alice has the room from 10:00 to 11:00
    private static final TimeSlot ALICE = slot("10:00", "11:00");

    private static TimeSlot slot(String start, String end) {
        return new TimeSlot(
                LocalDateTime.of(DAY, LocalTime.parse(start)),
                LocalDateTime.of(DAY, LocalTime.parse(end)));
    }

    // R2: a slot must start before it ends

    @Test
    void slotEndingBeforeItStartsIsRejected() {
        assertThatThrownBy(() -> slot("12:00", "09:00"))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void slotWithZeroDurationIsRejected() {
        assertThatThrownBy(() -> slot("10:00", "10:00"))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void slotWithMissingStartIsRejected() {
        assertThatThrownBy(() -> new TimeSlot(null, LocalDateTime.of(DAY, LocalTime.NOON)))
                .isInstanceOf(NullPointerException.class);
    }

    // R3: duration

    @Test
    void durationIsTheTimeBetweenStartAndEnd() {
        assertThat(slot("10:00", "11:30").duration()).isEqualTo(Duration.ofMinutes(90));
    }

    // R1: overlaps, no conflict

    @Test
    void bobStartingExactlyWhenAliceEndsDoesNotOverlap() {
        assertThat(ALICE.overlaps(slot("11:00", "12:00"))).isFalse();
    }

    @Test
    void inesEndingExactlyWhenAliceStartsDoesNotOverlap() {
        assertThat(ALICE.overlaps(slot("09:00", "10:00"))).isFalse();
    }

    @Test
    void carlaEntirelyBeforeAliceDoesNotOverlap() {
        assertThat(ALICE.overlaps(slot("08:00", "09:00"))).isFalse();
    }

    // R1: overlaps, conflict

    @Test
    void davidStartingDuringAliceOverlaps() {
        assertThat(ALICE.overlaps(slot("10:30", "11:30"))).isTrue();
    }

    @Test
    void emmaEndingDuringAliceOverlaps() {
        assertThat(ALICE.overlaps(slot("09:30", "10:30"))).isTrue();
    }

    @Test
    void julieInsideAliceOverlaps() {
        assertThat(ALICE.overlaps(slot("10:45", "10:50"))).isTrue();
    }

    @Test
    void gaelleSurroundingAliceOverlaps() {
        assertThat(ALICE.overlaps(slot("09:30", "11:30"))).isTrue();
    }

    @Test
    void hugoWithTheSameSlotOverlaps() {
        assertThat(ALICE.overlaps(slot("10:00", "11:00"))).isTrue();
    }

    @Test
    void overlapIsSymmetric() {
        TimeSlot david = slot("10:30", "11:30");
        assertThat(david.overlaps(ALICE)).isEqualTo(ALICE.overlaps(david));
    }

    // Value Object: equality by value

    @Test
    void twoSlotsWithSameStartAndEndAreEqual() {
        assertThat(slot("10:00", "11:00")).isEqualTo(ALICE);
    }
}
