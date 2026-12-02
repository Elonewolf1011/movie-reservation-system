CREATE TABLE movies (
    id               BIGINT        NOT NULL AUTO_INCREMENT,
    title            VARCHAR(200)  NOT NULL,
    description      VARCHAR(2000),
    genre            VARCHAR(50)   NOT NULL,
    duration_minutes INT           NOT NULL,
    poster_url       VARCHAR(500),
    created_at       DATETIME(6)   NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    PRIMARY KEY (id)
);

CREATE TABLE screens (
    id             BIGINT      NOT NULL AUTO_INCREMENT,
    name           VARCHAR(50) NOT NULL,
    total_rows     INT         NOT NULL,
    seats_per_row  INT         NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT uk_screens_name UNIQUE (name)
);

CREATE TABLE seats (
    id          BIGINT     NOT NULL AUTO_INCREMENT,
    screen_id   BIGINT     NOT NULL,
    row_label   VARCHAR(2) NOT NULL,
    seat_number INT        NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT fk_seats_screen FOREIGN KEY (screen_id) REFERENCES screens (id) ON DELETE CASCADE,
    CONSTRAINT uk_seats_position UNIQUE (screen_id, row_label, seat_number)
);

CREATE TABLE showtimes (
    id         BIGINT         NOT NULL AUTO_INCREMENT,
    movie_id   BIGINT         NOT NULL,
    screen_id  BIGINT         NOT NULL,
    start_time DATETIME(6)    NOT NULL,
    end_time   DATETIME(6)    NOT NULL,
    price      DECIMAL(10, 2) NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT fk_showtimes_movie  FOREIGN KEY (movie_id)  REFERENCES movies (id),
    CONSTRAINT fk_showtimes_screen FOREIGN KEY (screen_id) REFERENCES screens (id),
    INDEX idx_showtimes_screen_time (screen_id, start_time, end_time),
    INDEX idx_showtimes_movie (movie_id)
);