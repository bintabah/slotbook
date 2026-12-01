ALTER TABLE booking
    ADD COLUMN cancel_reason   VARCHAR(500),
    ADD COLUMN cancelled_by_id BIGINT REFERENCES users (id),
    ADD COLUMN cancelled_at    TIMESTAMPTZ;

ALTER TABLE booking
    ADD CONSTRAINT booking_cancellation_consistency_check CHECK (
        (status = 'ACTIVE'
            AND cancel_reason IS NULL
            AND cancelled_by_id IS NULL
            AND cancelled_at IS NULL)
        OR
        (status = 'CANCELLED'
            AND cancel_reason IS NOT NULL
            AND cancelled_by_id IS NOT NULL
            AND cancelled_at IS NOT NULL)
    );
