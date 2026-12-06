package com.slotbook.settings;

import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.EnumSet;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;

import com.slotbook.booking.TimeSlot;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;

@Entity
public class OpeningSettings {

    public static final Long SINGLETON_ID = 1L;

    @Id
    private Long id = SINGLETON_ID;

    @ElementCollection
    @CollectionTable(
            name = "opening_settings_day",
            joinColumns = @JoinColumn(name = "opening_settings_id"))
    @Enumerated(EnumType.STRING)
    @Column(name = "day_of_week", nullable = false, length = 10)
    private Set<DayOfWeek> openDays = new HashSet<>();

    @Column(nullable = false)
    private LocalTime openTime;

    @Column(nullable = false)
    private LocalTime closeTime;

    protected OpeningSettings() {
        // Required by JPA
    }

    public OpeningSettings(Set<DayOfWeek> openDays, LocalTime openTime, LocalTime closeTime) {
        update(openDays, openTime, closeTime);
    }

    public void update(Set<DayOfWeek> openDays, LocalTime openTime, LocalTime closeTime) {
        Objects.requireNonNull(openDays, "Open days must not be null");
        Objects.requireNonNull(openTime, "Open time must not be null");
        Objects.requireNonNull(closeTime, "Close time must not be null");
        if (openDays.isEmpty()) {
            throw new IllegalArgumentException("At least one open day is required");
        }
        if (!openTime.isBefore(closeTime)) {
            throw new IllegalArgumentException("Open time must be before close time");
        }
        this.openDays.clear();
        this.openDays.addAll(openDays);
        this.openTime = openTime;
        this.closeTime = closeTime;
    }

    public boolean isOpen(TimeSlot slot) {
        boolean sameDay = slot.start().toLocalDate().equals(slot.end().toLocalDate());
        boolean openDay = openDays.contains(slot.start().getDayOfWeek());
        boolean startsAfterOpening = !slot.start().toLocalTime().isBefore(openTime);
        boolean endsBeforeClosing = !slot.end().toLocalTime().isAfter(closeTime);
        return sameDay && openDay && startsAfterOpening && endsBeforeClosing;
    }

    public Long getId() {
        return id;
    }

    public Set<DayOfWeek> getOpenDays() {
        return openDays.isEmpty() ? EnumSet.noneOf(DayOfWeek.class) : EnumSet.copyOf(openDays);
    }

    public LocalTime getOpenTime() {
        return openTime;
    }

    public LocalTime getCloseTime() {
        return closeTime;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof OpeningSettings other)) {
            return false;
        }
        return id != null && id.equals(other.getId());
    }

    @Override
    public int hashCode() {
        return OpeningSettings.class.hashCode();
    }
}
