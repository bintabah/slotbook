package com.slotbook.settings;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.EnumSet;
import java.util.Set;

import org.junit.jupiter.api.Test;

import com.slotbook.booking.TimeSlot;

class OpeningSettingsTest {

    private static final LocalDate WEDNESDAY = LocalDate.of(2026, 12, 2);
    private static final LocalDate SUNDAY = LocalDate.of(2026, 12, 6);

    // Default configuration: Monday to Saturday, 8:00 to 20:00
    private static OpeningSettings defaultSettings() {
        return new OpeningSettings(
                EnumSet.range(DayOfWeek.MONDAY, DayOfWeek.SATURDAY),
                LocalTime.of(8, 0),
                LocalTime.of(20, 0));
    }

    private static TimeSlot slot(LocalDate day, String start, String end) {
        return new TimeSlot(
                LocalDateTime.of(day, LocalTime.parse(start)),
                LocalDateTime.of(day, LocalTime.parse(end)));
    }

    // The six cases

    @Test
    void wednesdayMorningIsOpen() {
        assertThat(defaultSettings().isOpen(slot(WEDNESDAY, "10:00", "11:00"))).isTrue();
    }

    @Test
    void sundayIsClosed() {
        assertThat(defaultSettings().isOpen(slot(SUNDAY, "10:00", "11:00"))).isFalse();
    }

    @Test
    void slotStartingBeforeOpeningIsRefused() {
        assertThat(defaultSettings().isOpen(slot(WEDNESDAY, "07:30", "09:00"))).isFalse();
    }

    @Test
    void slotEndingExactlyAtClosingIsAccepted() {
        assertThat(defaultSettings().isOpen(slot(WEDNESDAY, "19:00", "20:00"))).isTrue();
    }

    @Test
    void slotStartingExactlyAtOpeningIsAccepted() {
        assertThat(defaultSettings().isOpen(slot(WEDNESDAY, "08:00", "09:00"))).isTrue();
    }

    @Test
    void slotCrossingMidnightIsRefused() {
        TimeSlot overnight = new TimeSlot(
                LocalDateTime.of(WEDNESDAY, LocalTime.of(22, 0)),
                LocalDateTime.of(WEDNESDAY.plusDays(1), LocalTime.of(1, 0)));

        assertThat(defaultSettings().isOpen(overnight)).isFalse();
    }

    // One more boundary

    @Test
    void slotEndingAfterClosingIsRefused() {
        assertThat(defaultSettings().isOpen(slot(WEDNESDAY, "19:00", "21:00"))).isFalse();
    }

    // update()

    @Test
    void updateCanOpenOnSunday() {
        OpeningSettings settings = defaultSettings();
        settings.update(EnumSet.allOf(DayOfWeek.class), LocalTime.of(8, 0), LocalTime.of(20, 0));

        assertThat(settings.isOpen(slot(SUNDAY, "10:00", "11:00"))).isTrue();
    }

    @Test
    void noOpenDayIsRejected() {
        assertThatThrownBy(() -> defaultSettings().update(Set.of(), LocalTime.of(8, 0), LocalTime.of(20, 0)))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void closingBeforeOpeningIsRejected() {
        assertThatThrownBy(() -> defaultSettings().update(
                EnumSet.of(DayOfWeek.MONDAY), LocalTime.of(20, 0), LocalTime.of(8, 0)))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void openDaysAreReturnedInWeekOrder() {
        assertThat(defaultSettings().getOpenDays()).containsExactly(
                DayOfWeek.MONDAY, DayOfWeek.TUESDAY, DayOfWeek.WEDNESDAY,
                DayOfWeek.THURSDAY, DayOfWeek.FRIDAY, DayOfWeek.SATURDAY);
    }
}
