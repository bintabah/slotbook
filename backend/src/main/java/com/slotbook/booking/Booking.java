package com.slotbook.booking;

import java.time.Instant;
import java.util.Objects;

import com.slotbook.room.Room;
import com.slotbook.user.User;

import jakarta.persistence.Column;
import jakarta.persistence.Embedded;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;

@Entity
public class Booking {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "room_id", nullable = false)
    private Room room;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Embedded
    private TimeSlot slot;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private BookingStatus status;

    @Embedded
    private Cancellation cancellation;

    protected Booking() {
        // Required by JPA
    }

    public Booking(Room room, User user, TimeSlot slot) {
        this.room = Objects.requireNonNull(room, "Room must not be null");
        this.user = Objects.requireNonNull(user, "User must not be null");
        this.slot = Objects.requireNonNull(slot, "Time slot must not be null");
        this.status = BookingStatus.ACTIVE;
    }

    public void cancel(String reason, User by) {
        if (!isActive()) {
            throw new IllegalStateException("Booking is already cancelled");
        }
        this.cancellation = new Cancellation(reason, by, Instant.now());
        this.status = BookingStatus.CANCELLED;
    }

    public boolean isActive() {
        return status == BookingStatus.ACTIVE;
    }

    public Long getId() {
        return id;
    }

    public Room getRoom() {
        return room;
    }

    public User getUser() {
        return user;
    }

    public TimeSlot getSlot() {
        return slot;
    }

    public BookingStatus getStatus() {
        return status;
    }

    public Cancellation getCancellation() {
        return cancellation;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Booking other)) {
            return false;
        }
        return id != null && id.equals(other.getId());
    }

    @Override
    public int hashCode() {
        return Booking.class.hashCode();
    }
}
