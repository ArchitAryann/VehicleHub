# VehicleHub – Full-Stack Vehicle Rental Management System

**VehicleHub** is a production-structured, full-stack Vehicle Rental Management System built with **Java 21**, **Spring Boot 3**, **Spring Security**, **Spring Data JPA / Hibernate**, **MySQL 8**, and a responsive **HTML5 / CSS3 / JavaScript / Bootstrap 5** frontend.

---

## Key Features

### Customer Capabilities
- **Account & Session Security:** Register, sign in, manage profile & driver license details, and change password with BCrypt hashing and HTTP session (`JSESSIONID`) authentication.
- **Fleet Discovery & Search:** Browse Cars, Bikes, and Scooters; filter by category, brand/model/city keyword, hub location, price range, and real-time date availability.
- **Booking Engine:** Interactive date & hub selection, automatic rental duration & 18% GST calculation, active coupon validation, and pessimistic database locking to prevent double-booking or maintenance overlaps.
- **Simulated Payment Gateway:** Supports **UPI**, **Debit/Credit Card (simulation only — only last 4 digits sent; card numbers & CVVs are never stored)**, and **Net Banking**, with explicit **Success** and **Failure** simulation modes.
- **Post-Booking Management:** View booking history, cancel bookings with automated refund rules (100% rental refund 2+ days before pickup; 80% within 48 hours; full security deposit release), download printable HTML invoices, view pickup/return inspection records, and submit 1–5 star vehicle reviews.

### Admin Capabilities
- **Operations Dashboard:** 9 live KPI metrics plus 4 interactive Chart.js visualizations (Monthly Revenue, Booking Trends, Most Rented Vehicles, Category Distribution).
- **Vehicle & Hub Management:** Full CRUD for vehicles across Cars, Bikes, and Scooters, status management (`AVAILABLE`, `MAINTENANCE`, `INACTIVE`), and location hub management.
- **Booking & Inspection Control:** Complete active bookings, override cancellations, and record **Pickup** and **Return** inspections (fuel level, odometer, exterior/interior condition, extra charges).
- **Payment & Deposit Tracking:** View all simulated transactions, release or forfeit held security deposits, and track refunds.
- **Maintenance Scheduling:** Log scheduled/in-progress maintenance (automatically syncing vehicle availability status).
- **Coupons, Reviews & Reports:** Create/toggle discount coupons, moderate customer reviews, and generate date-range revenue & profit reports with CSV export.
- **Optional Email Notifications:** When SMTP environment variables are configured, VehicleHub sends registration, payment, cancellation/refund, and next-day pickup reminder emails. The application remains fully usable with email disabled.

---

## Project Structure

```text
VehicleHub/
├── frontend/
│   ├── index.html
│   ├── login.html
│   ├── admin-login.html
│   ├── register.html
│   ├── vehicles.html
│   ├── vehicle-details.html
│   ├── booking.html
│   ├── payment.html
│   ├── booking-confirmation.html
│   ├── customer-dashboard.html
│   ├── admin-dashboard.html
│   ├── css/styles.css
│   ├── js/
│   └── assets/vehicles/
├── backend/
│   ├── src/main/java/com/vehiclehub/
│   │   ├── config/
│   │   ├── controller/
│   │   ├── dto/
│   │   ├── exception/
│   │   ├── model/
│   │   ├── repository/
│   │   └── service/
│   ├── src/main/resources/application.properties
│   ├── src/test/
│   └── pom.xml
├── database/
│   ├── schema.sql
│   └── sample-data.sql
└── README.md
```

---

## Database Setup (MySQL 8)

1. Ensure MySQL 8 is running on `localhost:3306`.
2. Create the schema (or let Hibernate auto-validate/create on startup):
   ```sql
   SOURCE database/schema.sql;
   ```
3. *(Optional)* Seed sample SQL directly via `database/sample-data.sql`. For the college demonstration, the Java `DataInitializer` is enabled by default and loads the repeatable demo dataset. Set `SEED_DATA_ENABLED=false` when using an already populated database.

### Environment Variables
Set your MySQL credentials via environment variables (never commit real passwords):

```powershell
$env:DB_URL = "jdbc:mysql://localhost:3306/vehiclehub?createDatabaseIfNotExist=true&useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC"
$env:DB_USERNAME = "root"
$env:DB_PASSWORD = "your_mysql_password"
$env:JPA_DDL_AUTO = "update"    # use "validate" only after schema deployment
$env:SEED_DATA_ENABLED = "true"  # set false to skip demo seeding
$env:SESSION_COOKIE_SECURE = "true"  # set false only for local HTTP development
$env:MAIL_HOST = "smtp.example.com"    # leave empty to disable notifications
$env:MAIL_PORT = "587"
$env:MAIL_USERNAME = "your_smtp_username"
$env:MAIL_PASSWORD = "your_smtp_password"
$env:MAIL_FROM = "no-reply@example.com"
```

SMTP settings are optional. If `MAIL_HOST` is empty, notification delivery is skipped safely. SMTP delivery errors are logged and do not roll back bookings, payments, or cancellations.

---

## Running the Application

1. Build & run tests:
   ```bash
   cd VehicleHub/backend
   mvn test
   ```
2. Start the Spring Boot server (serves both `/api/**` and `../frontend/` on `http://localhost:8080`):
   ```bash
   cd VehicleHub/backend
   # For a fresh college-demo database, the default settings load the sample dataset.
   mvn spring-boot:run
   ```
3. Open `http://localhost:8080/index.html` in your browser.

### Development-only Seeded Accounts (via `DataInitializer`)

Set `$env:SEED_DATA_ENABLED = "true"` only on an isolated local database before using these sample accounts. They are not production credentials.

- **Admin:** `admin@vehiclehub.com` / `Admin@123` (sign in at `/admin-login.html`)
- **Customer 1:** `rohan@example.com` / `Customer@123` (sign in at `/login.html`)
- **Customer 2:** `priya@example.com` / `Customer@123` (sign in at `/login.html`)
- **Customer 3:** `neha@example.com` / `Customer@123`
- **Customer 4:** `ananya@example.com` / `Customer@123`
- **Customer 5:** `vikram@example.com` / `Customer@123`
- **Customer 6:** `kavya@example.com` / `Customer@123`
- **Customer 7:** `rohit@example.com` / `Customer@123`
- **Customer 8:** `simran@example.com` / `Customer@123`

### Active Sample Coupons
- `WELCOME15` — 15% off (up to ₹1,500, min ₹1,500)
- `DRIVE500` — Flat ₹500 off (min ₹3,000)
- `WEEKEND20` — 20% off (up to ₹2,500, min ₹5,000)

---

## REST API Reference (Postman-Compatible)

All authenticated endpoints use session cookies (`JSESSIONID`) issued on login.

### Authentication (`/api/auth`)
- `POST /api/auth/register` — Register a new customer
- `POST /api/auth/login` — Customer/general login (creates session)
- `POST /api/auth/admin/login` — Admin-only login (creates session)
- `POST /api/auth/logout` — Invalidate session
- `GET /api/auth/me` — Current authenticated user profile (`401` if unauthenticated)
- `GET /api/auth/session` — Non-failing session check `{ authenticated, user }`

### Public Fleet & Discovery
- `GET /api/locations` — List active hub locations
- `GET /api/vehicles` — Search/filter vehicles (`category`, `keyword`, `locationId`, `minPrice`, `maxPrice`, `pickupDate`, `returnDate`)
- `GET /api/vehicles/{id}` — Vehicle details & image gallery
- `GET /api/vehicles/{id}/availability?pickupDate=YYYY-MM-DD&returnDate=YYYY-MM-DD` — Check date availability & price estimate
- `GET /api/vehicles/{id}/blocked-dates` — Upcoming booked/maintenance ranges
- `GET /api/reviews/vehicle/{vehicleId}` — Vehicle reviews
- `GET /api/coupons/active` — Currently active coupons

### Customer Endpoints (Authenticated)
- `POST /api/coupons/validate` — Validate coupon against base rental amount
- `POST /api/bookings` — Create booking (pessimistic lock + conflict check)
- `GET /api/bookings/my` — Customer booking history
- `GET /api/bookings/{id}` — Booking detail
- `POST /api/bookings/{id}/cancel` — Cancel booking with refund calculation
- `POST /api/payments/simulate` — Simulate UPI / Card (last 4 only) / Net Banking payment (`SUCCESS` or `FAILURE`)
- `GET /api/payments/my` — Customer payment history
- `GET /api/payments/{id}/receipt` — Payment receipt
- `GET /api/invoices/booking/{bookingId}` — Invoice JSON
- `GET /api/invoices/booking/{bookingId}/download` — Download printable HTML invoice
- `GET /api/inspections/booking/{bookingId}` — View booking inspections
- `POST /api/reviews` — Submit review for a confirmed/completed booking
- `GET /api/reviews/my` — Customer's reviews
- `GET /api/customers/profile` / `PUT /api/customers/profile` — Profile management
- `POST /api/customers/change-password` — Update password
- `GET /api/customers/dashboard` — Customer KPIs & recent bookings

### Admin Endpoints (`ROLE_ADMIN` Required)
- `GET /api/admin/dashboard` — KPIs & chart series
- `GET/POST/PUT/DELETE /api/admin/vehicles/**`, `PATCH /api/admin/vehicles/{id}/status` — Fleet CRUD
- `GET/POST/PUT /api/admin/locations/**` — Location management
- `GET /api/admin/customers`, `PATCH /api/admin/customers/{id}/status` — Customer management
- `GET /api/admin/bookings`, `POST /api/admin/bookings/{id}/complete`, `POST /api/admin/bookings/{id}/cancel` — Booking management
- `GET /api/admin/payments`, `PATCH /api/admin/payments/{id}/deposit` — Payment & deposit management
- `GET/POST /api/admin/maintenance`, `PATCH /api/admin/maintenance/{id}/status` — Maintenance management
- `GET/POST /api/inspections` — Record pickup/return inspections
- `GET/POST/PUT /api/admin/coupons`, `PATCH /api/admin/coupons/{id}/toggle` — Coupon management
- `GET /api/admin/reviews`, `DELETE /api/admin/reviews/{id}` — Review moderation
- `GET /api/admin/reports/revenue`, `GET /api/admin/reports/revenue/csv` — Revenue report & CSV export
