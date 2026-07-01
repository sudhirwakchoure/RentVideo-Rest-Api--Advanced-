CREATE TABLE users (
    id BIGINT NOT NULL AUTO_INCREMENT,
    email VARCHAR(255) NOT NULL,
    password VARCHAR(255) NOT NULL,
    first_name VARCHAR(100) NOT NULL,
    last_name VARCHAR(100) NOT NULL,
    role VARCHAR(20) NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT uk_users_email UNIQUE (email)
);

CREATE TABLE videos (
    id BIGINT NOT NULL AUTO_INCREMENT,
    title VARCHAR(255) NOT NULL,
    director VARCHAR(255) NOT NULL,
    genre VARCHAR(100) NOT NULL,
    available BOOLEAN NOT NULL DEFAULT TRUE,
    deleted BOOLEAN NOT NULL DEFAULT FALSE,
    PRIMARY KEY (id)
);

CREATE TABLE rentals (
    id BIGINT NOT NULL AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    video_id BIGINT NOT NULL,
    rented_at TIMESTAMP(6) NOT NULL,
    returned_at TIMESTAMP(6) NULL,
    PRIMARY KEY (id),
    CONSTRAINT fk_rentals_user FOREIGN KEY (user_id) REFERENCES users (id),
    CONSTRAINT fk_rentals_video FOREIGN KEY (video_id) REFERENCES videos (id),
    INDEX idx_rentals_user_returned (user_id, returned_at),
    INDEX idx_rentals_video_returned (video_id, returned_at)
);
