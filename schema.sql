-- Initial schema for the Laundry Service Management System.
CREATE DATABASE IF NOT EXISTS laundry_service
    CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE laundry_service;

CREATE TABLE IF NOT EXISTS customers (
    customer_id INT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
    full_name VARCHAR(150) NOT NULL,
    contact_number VARCHAR(30) NOT NULL,
    address VARCHAR(255) NOT NULL,
    is_active TINYINT(1) NOT NULL DEFAULT 1,
    INDEX idx_customers_name (full_name),
    CONSTRAINT chk_customers_name CHECK (CHAR_LENGTH(TRIM(full_name)) > 0),
    CONSTRAINT chk_customers_address CHECK (CHAR_LENGTH(TRIM(address)) > 0),
    CONSTRAINT chk_customers_contact CHECK (
        contact_number REGEXP '^[+]?[0-9 -]+$'
        AND CHAR_LENGTH(REPLACE(REPLACE(REPLACE(contact_number, '+', ''), ' ', ''), '-', ''))
            BETWEEN 7 AND 15
    )
) ENGINE = InnoDB;

ALTER TABLE customers
    ADD COLUMN IF NOT EXISTS is_active TINYINT(1) NOT NULL DEFAULT 1;

CREATE TABLE IF NOT EXISTS services (
    service_id INT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
    service_name VARCHAR(100) NOT NULL,
    rate_per_kg DECIMAL(10,2) NOT NULL,
    CONSTRAINT uq_services_name UNIQUE (service_name),
    CONSTRAINT chk_services_name CHECK (CHAR_LENGTH(TRIM(service_name)) > 0),
    CONSTRAINT chk_services_rate CHECK (rate_per_kg > 0)
) ENGINE = InnoDB;

INSERT IGNORE INTO services (service_name, rate_per_kg) VALUES
    ('Wash & Fold', 70.00),
    ('Dry Cleaning', 90.00),
    ('Bedding', 65.00);

CREATE TABLE IF NOT EXISTS laundry_orders (
    order_id INT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
    customer_id INT UNSIGNED NOT NULL,
    service_id INT UNSIGNED NOT NULL,
    weight_kg DECIMAL(8,3) NOT NULL,
    rate_per_kg DECIMAL(10,2) NOT NULL DEFAULT 0.00,
    is_rush TINYINT NOT NULL DEFAULT 0,
    total_amount DECIMAL(16,2) GENERATED ALWAYS AS (
        ROUND(weight_kg * rate_per_kg * CASE WHEN is_rush = 1 THEN 1.20 ELSE 1.00 END, 2)
    ) STORED,
    order_status ENUM('RECEIVED', 'WASHING', 'READY_FOR_PICKUP', 'RELEASED', 'CANCELLED')
        NOT NULL DEFAULT 'RECEIVED',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    released_at DATETIME DEFAULT NULL,
    cancelled_at DATETIME DEFAULT NULL,
    INDEX idx_orders_status_date (order_status, created_at),
    INDEX idx_orders_created_at (created_at),
    INDEX idx_orders_released_at (released_at),
    CONSTRAINT fk_orders_customer FOREIGN KEY (customer_id)
        REFERENCES customers (customer_id) ON DELETE RESTRICT,
    CONSTRAINT fk_orders_service FOREIGN KEY (service_id)
        REFERENCES services (service_id) ON DELETE RESTRICT,
    CONSTRAINT chk_orders_weight CHECK (weight_kg > 0),
    CONSTRAINT chk_orders_rate CHECK (rate_per_kg > 0),
    CONSTRAINT chk_orders_rush CHECK (is_rush IN (0, 1))
) ENGINE = InnoDB AUTO_INCREMENT = 1001;

CREATE TABLE IF NOT EXISTS payments (
    order_id INT UNSIGNED PRIMARY KEY,
    amount_tendered DECIMAL(16,2) NOT NULL,
    paid_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_payments_paid_at (paid_at),
    CONSTRAINT fk_payments_order FOREIGN KEY (order_id)
        REFERENCES laundry_orders (order_id) ON DELETE RESTRICT,
    CONSTRAINT chk_payments_amount CHECK (amount_tendered >= 0)
) ENGINE = InnoDB;

DELIMITER $$

CREATE TRIGGER IF NOT EXISTS trg_orders_before_insert
BEFORE INSERT ON laundry_orders FOR EACH ROW
BEGIN
    DECLARE service_rate DECIMAL(10,2) DEFAULT NULL;

    IF NEW.order_status <> 'RECEIVED' THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'A new order must start as RECEIVED.';
    END IF;

    SELECT rate_per_kg INTO service_rate FROM services WHERE service_id = NEW.service_id;
    IF service_rate IS NULL THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Choose an existing laundry service.';
    END IF;

    SET NEW.rate_per_kg = service_rate;
    SET NEW.released_at = NULL;
    SET NEW.cancelled_at = NULL;
END$$

CREATE TRIGGER IF NOT EXISTS trg_orders_before_update
BEFORE UPDATE ON laundry_orders FOR EACH ROW
BEGIN
    DECLARE payment_amount DECIMAL(16,2) DEFAULT NULL;

    IF NEW.order_id <> OLD.order_id OR NEW.customer_id <> OLD.customer_id
        OR NEW.service_id <> OLD.service_id OR NEW.weight_kg <> OLD.weight_kg
        OR NEW.rate_per_kg <> OLD.rate_per_kg OR NEW.is_rush <> OLD.is_rush
        OR NEW.created_at <> OLD.created_at THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'The original order details are fixed.';
    END IF;

    SET NEW.released_at = OLD.released_at;
    SET NEW.cancelled_at = OLD.cancelled_at;

    IF NEW.order_status <> OLD.order_status THEN
        IF NOT (
            (OLD.order_status = 'RECEIVED' AND NEW.order_status IN ('WASHING', 'CANCELLED'))
            OR (OLD.order_status = 'WASHING' AND NEW.order_status = 'READY_FOR_PICKUP')
            OR (OLD.order_status = 'READY_FOR_PICKUP' AND NEW.order_status = 'RELEASED')
        ) THEN
            SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Invalid order status transition.';
        END IF;

        IF NEW.order_status IN ('RELEASED', 'CANCELLED') THEN
            SELECT amount_tendered INTO payment_amount
            FROM payments WHERE order_id = OLD.order_id FOR UPDATE;
        END IF;

        IF NEW.order_status = 'RELEASED' THEN
            IF payment_amount IS NULL THEN
                SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Collect full payment before release.';
            END IF;
            SET NEW.released_at = CURRENT_TIMESTAMP;
        ELSEIF NEW.order_status = 'CANCELLED' THEN
            IF payment_amount IS NOT NULL THEN
                SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'A paid order cannot be cancelled.';
            END IF;
            SET NEW.cancelled_at = CURRENT_TIMESTAMP;
        END IF;
    END IF;
END$$

CREATE TRIGGER IF NOT EXISTS trg_orders_before_delete
BEFORE DELETE ON laundry_orders FOR EACH ROW
BEGIN
    SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Order history is retained. Cancel eligible orders instead.';
END$$

CREATE TRIGGER IF NOT EXISTS trg_payments_before_insert
BEFORE INSERT ON payments FOR EACH ROW
BEGIN
    DECLARE status_at_payment VARCHAR(20) DEFAULT NULL;
    DECLARE charge DECIMAL(16,2) DEFAULT NULL;

    -- This lock serializes payment with cancellation and release of the same order.
    SELECT order_status, total_amount INTO status_at_payment, charge
    FROM laundry_orders WHERE order_id = NEW.order_id FOR UPDATE;

    IF status_at_payment IS NULL THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Choose an existing order.';
    ELSEIF status_at_payment IN ('CANCELLED', 'RELEASED') THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Only an open order can accept payment.';
    ELSEIF NEW.amount_tendered < charge THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Payment must cover the full order charge.';
    END IF;
END$$

CREATE TRIGGER IF NOT EXISTS trg_payments_before_update
BEFORE UPDATE ON payments FOR EACH ROW
BEGIN
    SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Recorded payments are fixed.';
END$$

CREATE TRIGGER IF NOT EXISTS trg_payments_before_delete
BEFORE DELETE ON payments FOR EACH ROW
BEGIN
    SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Payment history is retained.';
END$$

DELIMITER ;

CREATE OR REPLACE SQL SECURITY INVOKER VIEW v_order_details AS
SELECT
    o.order_id,
    CONCAT('O', o.order_id) AS order_number,
    o.customer_id,
    CONCAT('C', LPAD(o.customer_id, GREATEST(3, CHAR_LENGTH(o.customer_id)), '0')) AS customer_code,
    c.full_name AS customer_name,
    o.service_id,
    s.service_name,
    o.weight_kg,
    o.rate_per_kg,
    o.is_rush,
    o.total_amount,
    o.order_status,
    CASE WHEN p.order_id IS NULL THEN 'UNPAID' ELSE 'PAID' END AS payment_status,
    p.amount_tendered,
    p.amount_tendered - o.total_amount AS change_due,
    p.paid_at,
    o.created_at,
    o.released_at,
    o.cancelled_at
FROM laundry_orders AS o
JOIN customers AS c ON c.customer_id = o.customer_id
JOIN services AS s ON s.service_id = o.service_id
LEFT JOIN payments AS p ON p.order_id = o.order_id;
