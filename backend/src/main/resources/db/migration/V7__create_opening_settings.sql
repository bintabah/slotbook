CREATE TABLE opening_settings (
    id          BIGINT PRIMARY KEY CHECK (id = 1),
    open_time   TIME   NOT NULL,
    close_time  TIME   NOT NULL,
    CHECK (open_time < close_time)
);

CREATE TABLE opening_settings_day (
    opening_settings_id  BIGINT      NOT NULL REFERENCES opening_settings (id),
    day_of_week          VARCHAR(10) NOT NULL CHECK (day_of_week IN
        ('MONDAY', 'TUESDAY', 'WEDNESDAY', 'THURSDAY', 'FRIDAY', 'SATURDAY', 'SUNDAY')),
    PRIMARY KEY (opening_settings_id, day_of_week)
);

-- Default configuration (US10): Monday to Saturday, 8:00 to 20:00
INSERT INTO opening_settings (id, open_time, close_time)
VALUES (1, '08:00', '20:00');

INSERT INTO opening_settings_day (opening_settings_id, day_of_week)
VALUES (1, 'MONDAY'),
       (1, 'TUESDAY'),
       (1, 'WEDNESDAY'),
       (1, 'THURSDAY'),
       (1, 'FRIDAY'),
       (1, 'SATURDAY');
