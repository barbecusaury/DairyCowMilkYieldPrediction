-- Database initialization script matching the current JPA entities.
-- Run manually with MySQL, or let Hibernate create/update tables with ddl-auto=update.

CREATE DATABASE IF NOT EXISTS dairy_prediction
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

USE dairy_prediction;

CREATE TABLE IF NOT EXISTS cows (
    cow_id VARCHAR(20) PRIMARY KEY COMMENT 'Cow identifier',
    predicted_milk_yield DOUBLE NULL COMMENT 'Predicted daily milk yield',
    actual_milk_yield DOUBLE NULL COMMENT 'Actual daily milk yield'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='Cow master data';

CREATE TABLE IF NOT EXISTS cow_images (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT 'Image ID',
    cow_id VARCHAR(20) NOT NULL COMMENT 'Cow identifier',
    image_path VARCHAR(255) NOT NULL COMMENT 'Stored image path',
    upload_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT 'Upload time',
    width INT NULL COMMENT 'Image width',
    height INT NULL COMMENT 'Image height',
    file_size BIGINT NULL COMMENT 'File size in bytes',
    status VARCHAR(20) NULL DEFAULT 'UPLOADED' COMMENT 'Image status',
    CONSTRAINT fk_cow_images_cow
        FOREIGN KEY (cow_id) REFERENCES cows(cow_id)
        ON DELETE CASCADE,
    KEY idx_cow_images_cow_id (cow_id),
    KEY idx_cow_images_upload_time (upload_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='Cow image records';

CREATE TABLE IF NOT EXISTS milk_records (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT 'Milk record ID',
    cow_id VARCHAR(20) NOT NULL COMMENT 'Cow identifier',
    record_date DATE NOT NULL COMMENT 'Record date',
    amount DOUBLE NOT NULL COMMENT 'Daily milk yield',
    notes VARCHAR(500) NULL COMMENT 'Notes',
    source VARCHAR(50) NULL COMMENT 'Record source',
    CONSTRAINT fk_milk_records_cow
        FOREIGN KEY (cow_id) REFERENCES cows(cow_id)
        ON DELETE CASCADE,
    KEY idx_milk_records_cow_date (cow_id, record_date)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='Actual milk records';

CREATE TABLE IF NOT EXISTS milk_yield_predictions (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT 'Prediction ID',
    cow_id VARCHAR(20) NOT NULL COMMENT 'Cow identifier',
    prediction_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT 'Prediction time',
    predicted_milk_yield DOUBLE NOT NULL COMMENT 'Predicted daily milk yield',
    actual_milk_yield DOUBLE NULL COMMENT 'Actual daily milk yield',
    error_rate DOUBLE NULL COMMENT 'Error rate as a fraction',
    status VARCHAR(20) NOT NULL DEFAULT 'NORMAL' COMMENT 'Prediction status',
    image_path VARCHAR(255) NULL COMMENT 'Image path used for prediction',
    CONSTRAINT fk_predictions_cow
        FOREIGN KEY (cow_id) REFERENCES cows(cow_id)
        ON DELETE CASCADE,
    KEY idx_predictions_cow_id (cow_id),
    KEY idx_predictions_time (prediction_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='Milk yield prediction records';

CREATE TABLE IF NOT EXISTS milk_yield_trends (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT 'Trend ID',
    cow_id VARCHAR(20) NOT NULL COMMENT 'Cow identifier',
    month INT NOT NULL COMMENT 'Month',
    year INT NOT NULL COMMENT 'Year',
    average_yield DOUBLE NOT NULL COMMENT 'Average daily milk yield',
    trend_type VARCHAR(20) NULL COMMENT 'Trend type',
    change_rate DOUBLE NULL COMMENT 'Change rate as a fraction',
    CONSTRAINT fk_milk_yield_trends_cow
        FOREIGN KEY (cow_id) REFERENCES cows(cow_id)
        ON DELETE CASCADE,
    UNIQUE KEY uk_cow_year_month (cow_id, year, month),
    KEY idx_milk_trends_year_month (year, month)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='Milk yield trend records';

INSERT INTO cows (cow_id, predicted_milk_yield, actual_milk_yield)
VALUES
('HF-2024-089', 32.5, 31.8),
('HF-2024-075', 28.2, 27.9),
('HF-2024-062', 30.1, 27.5),
('HF-2024-058', 29.8, 29.5)
ON DUPLICATE KEY UPDATE
    predicted_milk_yield = VALUES(predicted_milk_yield),
    actual_milk_yield = VALUES(actual_milk_yield);

INSERT INTO cow_images (id, cow_id, image_path, upload_time, width, height, file_size, status)
VALUES
 (1, 'HF-2024-089', '/uploads/cows/HF-2024-089_20240120_143025.jpg', '2024-01-20 14:30:25', 1920, 1080, 2457600, 'NORMAL'),
 (2, 'HF-2024-075', '/uploads/cows/HF-2024-075_20240120_134540.jpg', '2024-01-20 13:45:40', 1920, 1080, 2356480, 'NORMAL'),
 (3, 'HF-2024-062', '/uploads/cows/HF-2024-062_20240120_131510.jpg', '2024-01-20 13:15:10', 1920, 1080, 2258970, 'NORMAL'),
 (4, 'HF-2024-058', '/uploads/cows/HF-2024-058_20240120_123025.jpg', '2024-01-20 12:30:25', 1920, 1080, 2157900, 'NORMAL')
ON DUPLICATE KEY UPDATE
    cow_id = VALUES(cow_id),
    image_path = VALUES(image_path),
    upload_time = VALUES(upload_time),
    width = VALUES(width),
    height = VALUES(height),
    file_size = VALUES(file_size),
    status = VALUES(status);

INSERT INTO milk_yield_predictions
    (id, cow_id, prediction_time, predicted_milk_yield, actual_milk_yield, error_rate, status, image_path)
VALUES
 (1, 'HF-2024-089', '2024-01-20 14:30:00', 32.5, 31.8, -0.0215, 'NORMAL', '/uploads/cows/HF-2024-089_20240120_143025.jpg'),
 (2, 'HF-2024-075', '2024-01-20 13:45:00', 28.2, 27.9, -0.0106, 'NORMAL', '/uploads/cows/HF-2024-075_20240120_134540.jpg'),
 (3, 'HF-2024-062', '2024-01-20 13:15:00', 30.1, 27.5, -0.0864, 'NORMAL', '/uploads/cows/HF-2024-062_20240120_131510.jpg'),
 (4, 'HF-2024-058', '2024-01-20 12:30:00', 29.8, 29.5, -0.0101, 'NORMAL', '/uploads/cows/HF-2024-058_20240120_123025.jpg')
ON DUPLICATE KEY UPDATE
    cow_id = VALUES(cow_id),
    prediction_time = VALUES(prediction_time),
    predicted_milk_yield = VALUES(predicted_milk_yield),
    actual_milk_yield = VALUES(actual_milk_yield),
    error_rate = VALUES(error_rate),
    status = VALUES(status),
    image_path = VALUES(image_path);

INSERT INTO milk_yield_trends (cow_id, year, month, average_yield, trend_type, change_rate)
VALUES
('HF-2024-089', 2024, 1, 28.0, 'INCREASING', 0.0000),
('HF-2024-089', 2024, 2, 29.5, 'INCREASING', 0.0536),
('HF-2024-089', 2024, 3, 31.2, 'INCREASING', 0.0576),
('HF-2024-089', 2024, 4, 32.5, 'INCREASING', 0.0417),
('HF-2024-089', 2024, 5, 31.8, 'DECREASING', -0.0215),
('HF-2024-089', 2024, 6, 30.5, 'DECREASING', -0.0409),
('HF-2024-089', 2024, 7, 32.5, 'INCREASING', 0.0656),
('HF-2024-075', 2024, 1, 26.0, 'INCREASING', 0.0000),
('HF-2024-075', 2024, 2, 27.5, 'INCREASING', 0.0577),
('HF-2024-075', 2024, 3, 28.2, 'INCREASING', 0.0255),
('HF-2024-075', 2024, 4, 28.8, 'INCREASING', 0.0213),
('HF-2024-075', 2024, 5, 28.5, 'STABLE', -0.0104),
('HF-2024-075', 2024, 6, 28.0, 'STABLE', -0.0175),
('HF-2024-075', 2024, 7, 28.2, 'STABLE', 0.0071),
('HF-2024-062', 2024, 1, 27.0, 'INCREASING', 0.0000),
('HF-2024-062', 2024, 2, 28.5, 'INCREASING', 0.0556),
('HF-2024-062', 2024, 3, 29.0, 'STABLE', 0.0175),
('HF-2024-062', 2024, 4, 30.1, 'STABLE', 0.0379),
('HF-2024-062', 2024, 5, 29.5, 'STABLE', -0.0199),
('HF-2024-062', 2024, 6, 28.8, 'STABLE', -0.0237),
('HF-2024-062', 2024, 7, 29.0, 'STABLE', 0.0069),
('HF-2024-058', 2024, 1, 28.0, 'INCREASING', 0.0000),
('HF-2024-058', 2024, 2, 28.5, 'STABLE', 0.0179),
('HF-2024-058', 2024, 3, 29.0, 'STABLE', 0.0175),
('HF-2024-058', 2024, 4, 29.8, 'STABLE', 0.0276),
('HF-2024-058', 2024, 5, 29.5, 'STABLE', -0.0101),
('HF-2024-058', 2024, 6, 29.2, 'STABLE', -0.0102),
('HF-2024-058', 2024, 7, 29.8, 'STABLE', 0.0205)
ON DUPLICATE KEY UPDATE
    average_yield = VALUES(average_yield),
    trend_type = VALUES(trend_type),
    change_rate = VALUES(change_rate);
