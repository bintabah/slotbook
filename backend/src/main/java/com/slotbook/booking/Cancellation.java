package com.slotbook.booking;

import java.time.Instant;
import java.util.Objects;

import com.slotbook.user.User;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;

@Embeddable
public class Cancellation {

    @Column(name = "cancel_reason", length = 500)
    private String reason;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "cancelled_by_id")
    private User cancelledBy;

    @Column(name = "cancelled_at")
    private Instant cancelledAt;

    protected Cancellation() {
        // Required by JPA
    }

    public Cancellation(String reason, User cancelledBy, Instant cancelledAt) {
        if (reason == null || reason.isBlank()) {
            throw new IllegalArgumentException("Cancellation reason must not be blank");
        }
        this.reason = reason.strip();
        this.cancelledBy = Objects.requireNonNull(cancelledBy, "Cancelled by must not be null");
        this.cancelledAt = Objects.requireNonNull(cancelledAt, "Cancelled at must not be null");
    }

    public String getReason() {
        return reason;
    }

    public User getCancelledBy() {
        return cancelledBy;
    }

    public Instant getCancelledAt() {
        return cancelledAt;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Cancellation other)) {
            return false;
        }
        return Objects.equals(reason, other.reason)
                && Objects.equals(cancelledBy, other.cancelledBy)
                && Objects.equals(cancelledAt, other.cancelledAt);
    }

    @Override
    public int hashCode() {
        return Objects.hash(reason, cancelledBy, cancelledAt);
    }
}
