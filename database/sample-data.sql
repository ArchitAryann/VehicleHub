-- VehicleHub Sample Data (MySQL 8)
USE vehiclehub;

-- Locations
INSERT INTO locations (id, name, city, address, phone, active) VALUES
(1, 'Downtown Central Hub', 'Bengaluru', '42 MG Road, Ashok Nagar, Bengaluru 560001', '+91-80-4112-1001', TRUE),
(2, 'Kempegowda Airport Terminal', 'Bengaluru', 'Terminal 1 Arrivals, Devanahalli, Bengaluru 560300', '+91-80-4112-1002', TRUE),
(3, 'Bandra West Lounge', 'Mumbai', '18 Linking Road, Bandra West, Mumbai 400050', '+91-22-2640-2001', TRUE),
(4, 'Connaught Place Station', 'New Delhi', 'Block B, Inner Circle, Connaught Place, New Delhi 110001', '+91-11-2341-3001', TRUE);

-- Users (Admin ID 1 already exists in the database; customer password: Customer@123 - BCrypt hashed)
INSERT INTO users (id, full_name, email, password_hash, phone, driver_license_number, address, role, active, created_at, updated_at) VALUES
(2, 'Rohan Sharma', 'rohan@example.com', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', '+91-98111-22334', 'KA01-20210045891', '14 Indiranagar 100ft Rd, Bengaluru', 'CUSTOMER', TRUE, NOW(), NOW()),
(3, 'Priya Nair', 'priya@example.com', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', '+91-98222-33445', 'MH02-20220078123', '22 Pali Hill, Bandra, Mumbai', 'CUSTOMER', TRUE, NOW(), NOW());

-- Vehicles (Cars, Bikes, Scooters)
INSERT INTO vehicles (id, brand, model, registration_number, category, fuel_type, transmission, seating_capacity, mileage, price_per_day, security_deposit, location_id, description, primary_image_url, status, created_at, updated_at) VALUES
(1, 'BMW', '330i M Sport', 'KA-01-VH-1001', 'CAR', 'PETROL', 'AUTOMATIC', 5, '16.1 km/l', 6500.00, 15000.00, 1, 'Executive sports sedan with twin-power turbo engine, leather cockpit, adaptive cruise control, and wireless CarPlay.', '/assets/vehicles/car-sedan.svg', 'AVAILABLE', NOW(), NOW()),
(2, 'Toyota', 'Fortuner Legender', 'KA-01-VH-1002', 'CAR', 'DIESEL', 'AUTOMATIC', 7, '14.2 km/l', 5800.00, 12000.00, 2, 'Full-size 7-seater SUV ideal for highway touring and family trips with dual-zone climate control and 360 camera.', '/assets/vehicles/car-suv.svg', 'AVAILABLE', NOW(), NOW()),
(3, 'Hyundai', 'Ioniq 5', 'MH-02-VH-1003', 'CAR', 'ELECTRIC', 'AUTOMATIC', 5, '631 km/charge', 5200.00, 10000.00, 3, 'All-electric futuristic crossover featuring ultra-fast charging, panoramic vision roof, and serene cabin.', '/assets/vehicles/car-ev.svg', 'AVAILABLE', NOW(), NOW()),
(4, 'Honda', 'City ZX Hybrid', 'DL-01-VH-1004', 'CAR', 'HYBRID', 'AUTOMATIC', 5, '27.1 km/l', 3200.00, 6000.00, 4, 'Refined e:HEV hybrid sedan delivering exceptional fuel efficiency and ADAS safety suite for city & intercity rides.', '/assets/vehicles/car-sedan.svg', 'AVAILABLE', NOW(), NOW()),
(5, 'Royal Enfield', 'Interceptor 650', 'KA-01-VH-2001', 'BIKE', 'PETROL', 'MANUAL', 2, '24.0 km/l', 1800.00, 4000.00, 1, 'Classic parallel-twin roadster with smooth 6-speed gearbox, dual-channel ABS, and touring ergonomics.', '/assets/vehicles/bike-cruiser.svg', 'AVAILABLE', NOW(), NOW()),
(6, 'Kawasaki', 'Ninja 400', 'MH-02-VH-2002', 'BIKE', 'PETROL', 'MANUAL', 2, '26.5 km/l', 2400.00, 5000.00, 3, 'Lightweight twin-cylinder sportbike engineered for crisp handling, responsive torque, and weekend canyon runs.', '/assets/vehicles/bike-sport.svg', 'AVAILABLE', NOW(), NOW()),
(7, 'KTM', '390 Adventure', 'KA-01-VH-2003', 'BIKE', 'PETROL', 'MANUAL', 2, '28.0 km/l', 2100.00, 4500.00, 2, 'Long-travel suspension adventure tourer equipped with traction control, quickshifter, and TFT navigation.', '/assets/vehicles/bike-cruiser.svg', 'MAINTENANCE', NOW(), NOW()),
(8, 'Ather', '450X Pro', 'KA-01-VH-3001', 'SCOOTER', 'ELECTRIC', 'AUTOMATIC', 2, '150 km/charge', 850.00, 2000.00, 1, 'Smart electric city scooter with touchscreen dashboard, Warp mode acceleration, and onboard navigation.', '/assets/vehicles/scooter-ev.svg', 'AVAILABLE', NOW(), NOW()),
(9, 'Vespa', 'SXL 150', 'MH-02-VH-3002', 'SCOOTER', 'PETROL', 'AUTOMATIC', 2, '45.0 km/l', 750.00, 1500.00, 3, 'Iconic Italian monocoque steel scooter offering agile urban commuting with ABS and under-seat storage.', '/assets/vehicles/scooter-classic.svg', 'AVAILABLE', NOW(), NOW()),
(10, 'Honda', 'Activa 6G Smart', 'DL-01-VH-3003', 'SCOOTER', 'PETROL', 'AUTOMATIC', 2, '52.0 km/l', 550.00, 1000.00, 4, 'Reliable everyday urban scooter with silent start, keyless smart fob, and telescopic front suspension.', '/assets/vehicles/scooter-classic.svg', 'AVAILABLE', NOW(), NOW()),
(11, 'Tata', 'Nexon EV Max', 'KA-01-VH-1005', 'CAR', 'ELECTRIC', 'AUTOMATIC', 5, '437 km/charge', 3900.00, 8000.00, 1, 'Practical electric SUV with a spacious cabin, fast charging, connected features, and a smooth city ride.', '/assets/vehicles/car-ev.svg', 'AVAILABLE', NOW(), NOW()),
(12, 'Mahindra', 'XUV700 AX7', 'KA-01-VH-1006', 'CAR', 'DIESEL', 'AUTOMATIC', 7, '16.5 km/l', 4600.00, 9000.00, 2, 'Feature-rich seven-seater SUV with panoramic skyroof, ADAS safety, and comfortable long-distance touring.', '/assets/vehicles/car-suv.svg', 'AVAILABLE', NOW(), NOW()),
(13, 'Yamaha', 'MT-15 V2', 'KA-01-VH-2004', 'BIKE', 'PETROL', 'MANUAL', 2, '48.0 km/l', 1200.00, 3000.00, 1, 'Lightweight street motorcycle with agile handling, LED lighting, and an economical liquid-cooled engine.', '/assets/vehicles/bike-sport.svg', 'AVAILABLE', NOW(), NOW()),
(14, 'TVS', 'Apache RTR 200', 'DL-01-VH-2005', 'BIKE', 'PETROL', 'MANUAL', 2, '38.0 km/l', 1100.00, 2800.00, 4, 'Sporty commuter bike with ride modes, dual-channel ABS, and a responsive engine for city routes.', '/assets/vehicles/bike-sport.svg', 'INACTIVE', NOW(), NOW()),
(15, 'Ola', 'S1 Pro Gen 2', 'MH-02-VH-3003', 'SCOOTER', 'ELECTRIC', 'AUTOMATIC', 2, '195 km/charge', 950.00, 2200.00, 3, 'Connected electric scooter with long range, multiple ride modes, navigation, and a spacious under-seat bay.', '/assets/vehicles/scooter-ev.svg', 'AVAILABLE', NOW(), NOW());

-- Vehicle Images
INSERT INTO vehicle_images (vehicle_id, image_url, caption, is_primary, sort_order) VALUES
(1, '/assets/vehicles/car-sedan.svg', 'Front Three-Quarter Profile', TRUE, 1),
(1, '/assets/vehicles/car-ev.svg', 'Night Executive Trim', FALSE, 2),
(2, '/assets/vehicles/car-suv.svg', 'Adventure SUV Stance', TRUE, 1),
(3, '/assets/vehicles/car-ev.svg', 'Electric Crossover Exterior', TRUE, 1),
(4, '/assets/vehicles/car-sedan.svg', 'Hybrid Sedan Side View', TRUE, 1),
(5, '/assets/vehicles/bike-cruiser.svg', 'Twin Cylinder Classic', TRUE, 1),
(6, '/assets/vehicles/bike-sport.svg', 'Track Aerodynamic Profile', TRUE, 1),
(7, '/assets/vehicles/bike-cruiser.svg', 'Adventure Spec', TRUE, 1),
(8, '/assets/vehicles/scooter-ev.svg', 'Smart Electric Commuter', TRUE, 1),
(9, '/assets/vehicles/scooter-classic.svg', 'Urban Heritage Finish', TRUE, 1),
(10, '/assets/vehicles/scooter-classic.svg', 'City Commuter View', TRUE, 1),
(11, '/assets/vehicles/car-ev.svg', 'Electric SUV Exterior', TRUE, 1),
(12, '/assets/vehicles/car-suv.svg', 'Premium Seven-Seater Profile', TRUE, 1),
(13, '/assets/vehicles/bike-sport.svg', 'Street Motorcycle Profile', TRUE, 1),
(14, '/assets/vehicles/bike-sport.svg', 'Sport Commuter Profile', TRUE, 1),
(15, '/assets/vehicles/scooter-ev.svg', 'Long Range Electric Scooter', TRUE, 1);

-- Coupons
INSERT INTO coupons (id, code, description, discount_type, discount_value, min_booking_amount, max_discount_amount, valid_from, valid_until, usage_limit, used_count, active, created_at) VALUES
(1, 'WELCOME15', '15% off on your rental (up to 1500)', 'PERCENTAGE', 15.00, 1500.00, 1500.00, '2026-01-01', '2027-12-31', 500, 1, TRUE, NOW()),
(2, 'DRIVE500', 'Flat 500 off on bookings above 3000', 'FIXED', 500.00, 3000.00, 500.00, '2026-01-01', '2027-12-31', 250, 0, TRUE, NOW()),
(3, 'WEEKEND20', '20% off weekend luxury rides (max 2500)', 'PERCENTAGE', 20.00, 5000.00, 2500.00, '2026-01-01', '2027-12-31', 100, 0, TRUE, NOW());

-- Historical Completed Booking + Payment + Invoice + Inspections + Review
INSERT INTO bookings (
    id, booking_reference, customer_id, vehicle_id,
    pickup_location_id, return_location_id,
    pickup_date, return_date, total_days,
    daily_rate_snapshot, security_deposit_snapshot,
    base_amount, discount_amount, tax_amount,
    final_amount, refund_amount, status, notes,
    created_at, updated_at
) VALUES
(1, 'VH-2026-1001', 2, 1, 1, 1,
 '2026-11-10', '2026-11-12', 3,
 6500.00, 15000.00, 19500.00, 1500.00,
 3240.00, 21240.00, 0.00, 'COMPLETED',
 'Weekend highway drive', NOW(), NOW()),

(2, 'VH-2026-1002', 3, 8, 1, 2,
 '2026-12-18', '2026-12-20', 3,
 850.00, 2000.00, 2550.00, 0.00,
 459.00, 3009.00, 0.00, 'CONFIRMED',
 'City commute & airport drop', NOW(), NOW());
INSERT INTO booking_coupons (booking_id, coupon_id, coupon_code_snapshot, dcd "E:\Projects\VehicleDemo\VehicleHub\backend"
mvn spring-boot:runiscount_applied, applied_at) VALUES
(1, 1, 'WELCOME15', 1500.00, NOW());

INSERT INTO payments (id, transaction_id, booking_id, customer_id, payment_method, payment_reference_masked, rental_amount, deposit_amount, total_paid, status, deposit_status, refund_status, refund_amount, paid_at, created_at) VALUES
(1, 'TXN-VH-20261110-001', 1, 2, 'UPI', 'UPI: rohan@okicici', 21240.00, 15000.00, 36240.00, 'SUCCESS', 'RELEASED', 'NONE', 0.00, '2026-11-09 14:20:00', NOW()),
(2, 'TXN-VH-20261205-002', 2, 3, 'CARD', 'CARD: **** 4242', 3009.00, 2000.00, 5009.00, 'SUCCESS', 'HELD', 'NONE', 0.00, '2026-12-05 11:05:00', NOW());

INSERT INTO invoices (id, invoice_number, booking_id, payment_id, subtotal, discount_amount, tax_amount, deposit_amount, total_amount, issued_at, billing_name, billing_email, billing_address) VALUES
(1, 'INV-2026-1001', 1, 1, 19500.00, 1500.00, 3240.00, 15000.00, 36240.00, NOW(), 'Rohan Sharma', 'rohan@example.com', '14 Indiranagar 100ft Rd, Bengaluru'),
(2, 'INV-2026-1002', 2, 2, 2550.00, 0.00, 459.00, 2000.00, 5009.00, NOW(), 'Priya Nair', 'priya@example.com', '22 Pali Hill, Bandra, Mumbai');

INSERT INTO maintenance (id, vehicle_id, maintenance_type, description, service_center, cost, start_date, end_date, status, created_by, created_at, updated_at) VALUES
(1, 7, 'Periodic 10,000 km Service', 'Chain sprocket replacement, brake pad check, engine oil and fork seal inspection.', 'KTM Pro Service Bengaluru', 6450.00, '2026-12-05', '2026-12-12', 'IN_PROGRESS', 1, NOW(), NOW());

INSERT INTO inspections (id, booking_id, vehicle_id, inspector_id, inspection_type, fuel_level, odometer_reading, exterior_condition, interior_condition, damage_notes, extra_charges, inspected_at) VALUES
(1, 1, 1, 1, 'PICKUP', '100% Full', 14210, 'Clean, zero scratches', 'Spotless leather cabin', 'No pre-existing damage', 0.00, NOW()),
(2, 1, 1, 1, 'RETURN', '100% Full', 14580, 'Clean, intact alloys', 'Clean interior', 'Returned in excellent condition', 0.00, NOW());

INSERT INTO reviews (id, booking_id, customer_id, vehicle_id, rating, title, comment, created_at, updated_at) VALUES
(1, 1, 2, 1, 5, 'Effortless highway cruiser', 'The BMW 330i was spotless at pickup and handled wonderfully on the expressway. Invoice and deposit release were seamless.', NOW(), NOW());
