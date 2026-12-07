-- VehicleHub Database Schema (MySQL 8)
CREATE DATABASE IF NOT EXISTS vehiclehub
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

USE vehiclehub;

-- 1. users
CREATE TABLE IF NOT EXISTS users (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    full_name VARCHAR(120) NOT NULL,
    email VARCHAR(160) NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    phone VARCHAR(25) NOT NULL,
    driver_license_number VARCHAR(60),
    address VARCHAR(255),
    role VARCHAR(20) NOT NULL DEFAULT 'CUSTOMER',
    CONSTRAINT chk_users_role CHECK (role IN ('CUSTOMER', 'ADMIN')),
    active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT uk_users_email UNIQUE (email),
    INDEX idx_users_role (role),
    INDEX idx_users_active (active)
) ENGINE=InnoDB;

-- 2. locations
CREATE TABLE IF NOT EXISTS locations (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(120) NOT NULL,
    city VARCHAR(80) NOT NULL,
    address VARCHAR(255) NOT NULL,
    phone VARCHAR(25),
    active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uk_locations_name_city UNIQUE (name, city),
    INDEX idx_locations_city (city),
    INDEX idx_locations_active (active)
) ENGINE=InnoDB;

-- 3. vehicles
CREATE TABLE IF NOT EXISTS vehicles (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    brand VARCHAR(80) NOT NULL,
    model VARCHAR(100) NOT NULL,
    registration_number VARCHAR(40) NOT NULL,
    category VARCHAR(20) NOT NULL,
    fuel_type VARCHAR(20) NOT NULL,
    transmission VARCHAR(20) NOT NULL,
    seating_capacity INT NOT NULL,
    mileage VARCHAR(50) NOT NULL,
    price_per_day DECIMAL(10, 2) NOT NULL,
    security_deposit DECIMAL(10, 2) NOT NULL,
    location_id BIGINT NOT NULL,
    description TEXT,
    primary_image_url VARCHAR(500),
    status VARCHAR(20) NOT NULL DEFAULT 'AVAILABLE',
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT chk_vehicles_category CHECK (category IN ('CAR', 'BIKE', 'SCOOTER')),
    CONSTRAINT chk_vehicles_fuel CHECK (fuel_type IN ('PETROL', 'DIESEL', 'ELECTRIC', 'HYBRID', 'CNG')),
    CONSTRAINT chk_vehicles_transmission CHECK (transmission IN ('MANUAL', 'AUTOMATIC')),
    CONSTRAINT chk_vehicles_status CHECK (status IN ('AVAILABLE', 'MAINTENANCE', 'INACTIVE')),
    CONSTRAINT uk_vehicles_reg_no UNIQUE (registration_number),
    CONSTRAINT fk_vehicles_location FOREIGN KEY (location_id) REFERENCES locations(id),
    INDEX idx_vehicles_category (category),
    INDEX idx_vehicles_status (status),
    INDEX idx_vehicles_price (price_per_day),
    INDEX idx_vehicles_brand_model (brand, model)
) ENGINE=InnoDB;

-- 4. vehicle_images
CREATE TABLE IF NOT EXISTS vehicle_images (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    vehicle_id BIGINT NOT NULL,
    image_url VARCHAR(500) NOT NULL,
    caption VARCHAR(150),
    is_primary BOOLEAN NOT NULL DEFAULT FALSE,
    sort_order INT NOT NULL DEFAULT 0,
    CONSTRAINT fk_vehicle_images_vehicle FOREIGN KEY (vehicle_id) REFERENCES vehicles(id) ON DELETE CASCADE,
    INDEX idx_vehicle_images_vehicle (vehicle_id)
) ENGINE=InnoDB;

-- 5. bookings
CREATE TABLE IF NOT EXISTS bookings (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    booking_reference VARCHAR(40) NOT NULL,
    customer_id BIGINT NOT NULL,
    vehicle_id BIGINT NOT NULL,
    pickup_location_id BIGINT NOT NULL,
    return_location_id BIGINT NOT NULL,
    pickup_date DATE NOT NULL,
    return_date DATE NOT NULL,
    total_days INT NOT NULL,
    daily_rate_snapshot DECIMAL(10, 2) NOT NULL,
    security_deposit_snapshot DECIMAL(10, 2) NOT NULL,
    base_amount DECIMAL(12, 2) NOT NULL,
    discount_amount DECIMAL(12, 2) NOT NULL DEFAULT 0.00,
    tax_amount DECIMAL(12, 2) NOT NULL DEFAULT 0.00,
    final_amount DECIMAL(12, 2) NOT NULL,
    status VARCHAR(25) NOT NULL DEFAULT 'PENDING_PAYMENT',
    CONSTRAINT chk_bookings_status CHECK (status IN ('PENDING_PAYMENT', 'CONFIRMED', 'CANCELLED', 'COMPLETED')),
    cancellation_reason VARCHAR(255),
    cancelled_at TIMESTAMP NULL,
    refund_amount DECIMAL(12, 2) NOT NULL DEFAULT 0.00,
    notes VARCHAR(500),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT uk_bookings_reference UNIQUE (booking_reference),
    CONSTRAINT fk_bookings_customer FOREIGN KEY (customer_id) REFERENCES users(id),
    CONSTRAINT fk_bookings_vehicle FOREIGN KEY (vehicle_id) REFERENCES vehicles(id),
    CONSTRAINT fk_bookings_pickup_loc FOREIGN KEY (pickup_location_id) REFERENCES locations(id),
    CONSTRAINT fk_bookings_return_loc FOREIGN KEY (return_location_id) REFERENCES locations(id),
    INDEX idx_bookings_customer (customer_id),
    INDEX idx_bookings_vehicle_dates (vehicle_id, status, pickup_date, return_date),
    INDEX idx_bookings_status (status)
) ENGINE=InnoDB;

-- 6. coupons
CREATE TABLE IF NOT EXISTS coupons (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    code VARCHAR(40) NOT NULL,
    description VARCHAR(255) NOT NULL,
    discount_type VARCHAR(20) NOT NULL,
    CONSTRAINT chk_coupons_discount_type CHECK (discount_type IN ('PERCENTAGE', 'FIXED')),
    discount_value DECIMAL(10, 2) NOT NULL,
    min_booking_amount DECIMAL(10, 2) NOT NULL DEFAULT 0.00,
    max_discount_amount DECIMAL(10, 2),
    valid_from DATE NOT NULL,
    valid_until DATE NOT NULL,
    usage_limit INT NOT NULL DEFAULT 100,
    used_count INT NOT NULL DEFAULT 0,
    active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uk_coupons_code UNIQUE (code),
    INDEX idx_coupons_active_dates (active, valid_from, valid_until)
) ENGINE=InnoDB;

-- 7. booking_coupons
CREATE TABLE IF NOT EXISTS booking_coupons (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    booking_id BIGINT NOT NULL,
    coupon_id BIGINT NOT NULL,
    coupon_code_snapshot VARCHAR(40) NOT NULL,
    discount_applied DECIMAL(12, 2) NOT NULL,
    applied_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uk_booking_coupons_booking UNIQUE (booking_id),
    CONSTRAINT fk_booking_coupons_booking FOREIGN KEY (booking_id) REFERENCES bookings(id) ON DELETE CASCADE,
    CONSTRAINT fk_booking_coupons_coupon FOREIGN KEY (coupon_id) REFERENCES coupons(id),
    INDEX idx_booking_coupons_coupon (coupon_id)
) ENGINE=InnoDB;

-- 8. payments
CREATE TABLE IF NOT EXISTS payments (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    transaction_id VARCHAR(64) NOT NULL,
    booking_id BIGINT NOT NULL,
    customer_id BIGINT NOT NULL,
    payment_method VARCHAR(25) NOT NULL,
    payment_reference_masked VARCHAR(120) NOT NULL,
    rental_amount DECIMAL(12, 2) NOT NULL,
    deposit_amount DECIMAL(12, 2) NOT NULL,
    total_paid DECIMAL(12, 2) NOT NULL,
    status VARCHAR(25) NOT NULL,
    deposit_status VARCHAR(25) NOT NULL DEFAULT 'NOT_COLLECTED',
    refund_status VARCHAR(25) NOT NULL DEFAULT 'NONE',
    CONSTRAINT chk_payments_method CHECK (payment_method IN ('UPI', 'CARD', 'NET_BANKING')),
    CONSTRAINT chk_payments_status CHECK (status IN ('PENDING', 'SUCCESS', 'FAILED', 'REFUNDED', 'PARTIAL_REFUND')),
    CONSTRAINT chk_payments_deposit_status CHECK (deposit_status IN ('HELD', 'RELEASED', 'FORFEITED', 'NOT_COLLECTED')),
    CONSTRAINT chk_payments_refund_status CHECK (refund_status IN ('NONE', 'INITIATED', 'PROCESSED')),
    refund_amount DECIMAL(12, 2) NOT NULL DEFAULT 0.00,
    failure_reason VARCHAR(255),
    paid_at TIMESTAMP NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uk_payments_transaction_id UNIQUE (transaction_id),
    CONSTRAINT fk_payments_booking FOREIGN KEY (booking_id) REFERENCES bookings(id),
    CONSTRAINT fk_payments_customer FOREIGN KEY (customer_id) REFERENCES users(id),
    INDEX idx_payments_booking (booking_id),
    INDEX idx_payments_customer (customer_id),
    INDEX idx_payments_status (status)
) ENGINE=InnoDB;

-- 9. invoices
CREATE TABLE IF NOT EXISTS invoices (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    invoice_number VARCHAR(50) NOT NULL,
    booking_id BIGINT NOT NULL,
    payment_id BIGINT NOT NULL,
    subtotal DECIMAL(12, 2) NOT NULL,
    discount_amount DECIMAL(12, 2) NOT NULL DEFAULT 0.00,
    tax_amount DECIMAL(12, 2) NOT NULL DEFAULT 0.00,
    deposit_amount DECIMAL(12, 2) NOT NULL DEFAULT 0.00,
    total_amount DECIMAL(12, 2) NOT NULL,
    issued_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    billing_name VARCHAR(120) NOT NULL,
    billing_email VARCHAR(160) NOT NULL,
    billing_address VARCHAR(255),
    CONSTRAINT uk_invoices_number UNIQUE (invoice_number),
    CONSTRAINT uk_invoices_booking UNIQUE (booking_id),
    CONSTRAINT fk_invoices_booking FOREIGN KEY (booking_id) REFERENCES bookings(id),
    CONSTRAINT fk_invoices_payment FOREIGN KEY (payment_id) REFERENCES payments(id)
) ENGINE=InnoDB;

-- 10. maintenance
CREATE TABLE IF NOT EXISTS maintenance (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    vehicle_id BIGINT NOT NULL,
    maintenance_type VARCHAR(100) NOT NULL,
    description VARCHAR(500) NOT NULL,
    service_center VARCHAR(150) NOT NULL,
    cost DECIMAL(10, 2) NOT NULL DEFAULT 0.00,
    start_date DATE NOT NULL,
    end_date DATE NOT NULL,
    status VARCHAR(25) NOT NULL DEFAULT 'SCHEDULED',
    CONSTRAINT chk_maintenance_status CHECK (status IN ('SCHEDULED', 'IN_PROGRESS', 'COMPLETED')),
    created_by BIGINT NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_maintenance_vehicle FOREIGN KEY (vehicle_id) REFERENCES vehicles(id),
    CONSTRAINT fk_maintenance_user FOREIGN KEY (created_by) REFERENCES users(id),
    INDEX idx_maintenance_vehicle_dates (vehicle_id, status, start_date, end_date)
) ENGINE=InnoDB;

-- 11. inspections
CREATE TABLE IF NOT EXISTS inspections (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    booking_id BIGINT NOT NULL,
    vehicle_id BIGINT NOT NULL,
    inspector_id BIGINT NOT NULL,
    inspection_type VARCHAR(20) NOT NULL,
    CONSTRAINT chk_inspections_type CHECK (inspection_type IN ('PICKUP', 'RETURN')),
    fuel_level VARCHAR(40) NOT NULL,
    odometer_reading INT NOT NULL,
    exterior_condition VARCHAR(255) NOT NULL,
    interior_condition VARCHAR(255) NOT NULL,
    damage_notes VARCHAR(500),
    extra_charges DECIMAL(10, 2) NOT NULL DEFAULT 0.00,
    inspected_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uk_inspections_booking_type UNIQUE (booking_id, inspection_type),
    CONSTRAINT fk_inspections_booking FOREIGN KEY (booking_id) REFERENCES bookings(id),
    CONSTRAINT fk_inspections_vehicle FOREIGN KEY (vehicle_id) REFERENCES vehicles(id),
    CONSTRAINT fk_inspections_inspector FOREIGN KEY (inspector_id) REFERENCES users(id),
    INDEX idx_inspections_vehicle (vehicle_id)
) ENGINE=InnoDB;

-- 12. reviews
CREATE TABLE IF NOT EXISTS reviews (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    booking_id BIGINT NOT NULL,
    customer_id BIGINT NOT NULL,
    vehicle_id BIGINT NOT NULL,
    rating INT NOT NULL,
    title VARCHAR(140) NOT NULL,
    comment VARCHAR(1000) NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT uk_reviews_booking UNIQUE (booking_id),
    CONSTRAINT chk_reviews_rating CHECK (rating BETWEEN 1 AND 5),
    CONSTRAINT fk_reviews_booking FOREIGN KEY (booking_id) REFERENCES bookings(id),
    CONSTRAINT fk_reviews_customer FOREIGN KEY (customer_id) REFERENCES users(id),
    CONSTRAINT fk_reviews_vehicle FOREIGN KEY (vehicle_id) REFERENCES vehicles(id),
    INDEX idx_reviews_vehicle (vehicle_id),
    INDEX idx_reviews_customer (customer_id)
) ENGINE=InnoDB;
