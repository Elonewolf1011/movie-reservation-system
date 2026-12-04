CREATE TABLE reservations (
    id           BIGINT         NOT NULL AUTO_INCREMENT,
    user_id      BIGINT         NOT NULL,
    showtime_id  BIGINT         NOT NULL,
    status       VARCHAR(20)    NOT NULL,
    total_price  DECIMAL(10, 2) NOT NULL,
    created_at   DATETIME(6)    NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    cancelled_at DATETIME(6),
    PRIMARY KEY (id),
    CONSTRAINT fk_reservations_user     FOREIGN KEY (user_id)     REFERENCES users (id),
    CONSTRAINT fk_reservations_showtime FOREIGN KEY (showtime_id) REFERENCES showtimes (id),
    INDEX idx_reservations_user (user_id),
    INDEX idx_reservations_showtime (showtime_id)
);

CREATE TABLE reservation_seats (
    id             BIGINT NOT NULL AUTO_INCREMENT,
    reservation_id BIGINT NOT NULL,
    showtime_id    BIGINT NOT NULL,
    seat_id        BIGINT NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT fk_rs_reservation FOREIGN KEY (reservation_id) REFERENCES reservations (id) ON DELETE CASCADE,
    CONSTRAINT fk_rs_showtime    FOREIGN KEY (showtime_id)    REFERENCES showtimes (id),
    CONSTRAINT fk_rs_seat        FOREIGN KEY (seat_id)        REFERENCES seats (id),
    CONSTRAINT uk_rs_showtime_seat UNIQUE (showtime_id, seat_id)
);