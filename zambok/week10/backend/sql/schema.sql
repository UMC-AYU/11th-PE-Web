-- 배포용 빈 데이터베이스에서 한 번 실행해요. (synchronize: false라서 테이블을 직접 만들어야 해요.)
CREATE TABLE IF NOT EXISTS `member` (
    `member_id` INT NOT NULL AUTO_INCREMENT,
    `email` VARCHAR(254) NOT NULL,
    `password` VARCHAR(60) NOT NULL,
    `nickname` VARCHAR(50) NOT NULL,
    `created_at` DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    `updated_at` DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
    PRIMARY KEY (`member_id`),
    UNIQUE KEY `UQ_member_email` (`email`),
    UNIQUE KEY `UQ_member_nickname` (`nickname`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS `rating` (
    `rating_id` INT NOT NULL AUTO_INCREMENT,
    `member_id` INT NOT NULL,
    `movie_id` INT NOT NULL,
    `score` INT NOT NULL,
    `comment` TEXT NULL,
    `created_at` DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    `updated_at` DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
    PRIMARY KEY (`rating_id`),
    UNIQUE KEY `UQ_rating_member_movie` (`member_id`, `movie_id`),
    CONSTRAINT `FK_rating_member` FOREIGN KEY (`member_id`) REFERENCES `member` (`member_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS `favorite` (
    `favorite_id` INT NOT NULL AUTO_INCREMENT,
    `member_id` INT NOT NULL,
    `movie_id` INT NOT NULL,
    `created_at` DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    `updated_at` DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
    PRIMARY KEY (`favorite_id`),
    UNIQUE KEY `UQ_favorite_member_movie` (`member_id`, `movie_id`),
    CONSTRAINT `FK_favorite_member` FOREIGN KEY (`member_id`) REFERENCES `member` (`member_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
