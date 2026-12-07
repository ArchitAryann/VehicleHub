package com.vehiclehub.config;

import com.vehiclehub.model.*;
import com.vehiclehub.model.enums.*;
import com.vehiclehub.repository.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

@Component
@Profile("!test")
@ConditionalOnProperty(name = "vehiclehub.seed.enabled", havingValue = "true")
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final LocationRepository locationRepository;
    private final VehicleRepository vehicleRepository;
    private final CouponRepository couponRepository;
    private final BookingRepository bookingRepository;
    private final BookingCouponRepository bookingCouponRepository;
    private final PaymentRepository paymentRepository;
    private final InvoiceRepository invoiceRepository;
    private final MaintenanceRepository maintenanceRepository;
    private final InspectionRepository inspectionRepository;
    private final ReviewRepository reviewRepository;
    private final PasswordEncoder passwordEncoder;

    public DataInitializer(
            UserRepository userRepository,
            LocationRepository locationRepository,
            VehicleRepository vehicleRepository,
            CouponRepository couponRepository,
            BookingRepository bookingRepository,
            BookingCouponRepository bookingCouponRepository,
            PaymentRepository paymentRepository,
            InvoiceRepository invoiceRepository,
            MaintenanceRepository maintenanceRepository,
            InspectionRepository inspectionRepository,
            ReviewRepository reviewRepository,
            PasswordEncoder passwordEncoder
    ) {
        this.userRepository = userRepository;
        this.locationRepository = locationRepository;
        this.vehicleRepository = vehicleRepository;
        this.couponRepository = couponRepository;
        this.bookingRepository = bookingRepository;
        this.bookingCouponRepository = bookingCouponRepository;
        this.paymentRepository = paymentRepository;
        this.invoiceRepository = invoiceRepository;
        this.maintenanceRepository = maintenanceRepository;
        this.inspectionRepository = inspectionRepository;
        this.reviewRepository = reviewRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public void run(String... args) {
        if (userRepository.count() > 0 || locationRepository.count() > 0) {
            ensureDemoUsers();
            return;
        }

        User admin = createUser("Arjun Mehta (Admin)", "admin@vehiclehub.com", "Admin@123",
                "+91-98000-00001", "DL-ADM-2026001", "VehicleHub HQ, Bengaluru", Role.ADMIN);
        User rohan = createUser("Rohan Sharma", "rohan@example.com", "Customer@123",
                "+91-98111-22334", "KA01-20210045891", "14 Indiranagar 100ft Rd, Bengaluru", Role.CUSTOMER);
        User priya = createUser("Priya Nair", "priya@example.com", "Customer@123",
                "+91-98222-33445", "MH02-20220078123", "22 Pali Hill, Bandra, Mumbai", Role.CUSTOMER);
        User neha = createUser("Neha Kapoor", "neha@example.com", "Customer@123",
                "+91-98333-44556", "DL04-20230091234", "8 Koramangala 5th Block, Bengaluru", Role.CUSTOMER);
        User ananya = createUser("Ananya Iyer", "ananya@example.com", "Customer@123",
                "+91-98444-55667", "TN09-20240123456", "16 Adyar Main Road, Chennai", Role.CUSTOMER);
        User vikram = createUser("Vikram Singh", "vikram@example.com", "Customer@123",
                "+91-98555-66778", "RJ14-20221234567", "41 C Scheme, Jaipur", Role.CUSTOMER);
        User kavya = createUser("Kavya Rao", "kavya@example.com", "Customer@123",
                "+91-98666-77889", "TS08-20239876543", "12 Jubilee Hills, Hyderabad", Role.CUSTOMER);
        User rohit = createUser("Rohit Deshmukh", "rohit@example.com", "Customer@123",
                "+91-98777-88990", "MH12-20234567890", "19 Kalyani Nagar, Pune", Role.CUSTOMER);
        User simran = createUser("Simran Kaur", "simran@example.com", "Customer@123",
                "+91-98888-99001", "PB10-20235678901", "7 Sector 17, Chandigarh", Role.CUSTOMER);

        Location blrHub = createLocation("Downtown Central Hub", "Bengaluru", "42 MG Road, Ashok Nagar, Bengaluru 560001", "+91-80-4112-1001");
        Location blrAir = createLocation("Kempegowda Airport Terminal", "Bengaluru", "Terminal 1 Arrivals, Devanahalli, Bengaluru 560300", "+91-80-4112-1002");
        Location mumHub = createLocation("Bandra West Lounge", "Mumbai", "18 Linking Road, Bandra West, Mumbai 400050", "+91-22-2640-2001");
        Location delHub = createLocation("Connaught Place Station", "New Delhi", "Block B, Inner Circle, Connaught Place, New Delhi 110001", "+91-11-2341-3001");

        Vehicle bmw = createVehicle("BMW", "330i M Sport", "KA-01-VH-1001", VehicleCategory.CAR,
                FuelType.PETROL, TransmissionType.AUTOMATIC, 5, "16.1 km/l",
                "6500.00", "15000.00", blrHub,
                "Executive sports sedan with twin-power turbo engine, leather cockpit, adaptive cruise control, and wireless CarPlay.",
                "/assets/vehicles/car-sedan.svg", VehicleStatus.AVAILABLE,
                List.of("/assets/vehicles/car-sedan.svg", "/assets/vehicles/car-ev.svg"));

        createVehicle("Toyota", "Fortuner Legender", "KA-01-VH-1002", VehicleCategory.CAR,
                FuelType.DIESEL, TransmissionType.AUTOMATIC, 7, "14.2 km/l",
                "5800.00", "12000.00", blrAir,
                "Full-size 7-seater SUV ideal for highway touring and family trips with dual-zone climate control and 360 camera.",
                "/assets/vehicles/car-suv.svg", VehicleStatus.AVAILABLE,
                List.of("/assets/vehicles/car-suv.svg"));

        createVehicle("Hyundai", "Ioniq 5", "MH-02-VH-1003", VehicleCategory.CAR,
                FuelType.ELECTRIC, TransmissionType.AUTOMATIC, 5, "631 km/charge",
                "5200.00", "10000.00", mumHub,
                "All-electric futuristic crossover featuring ultra-fast charging, panoramic vision roof, and serene cabin.",
                "/assets/vehicles/car-ev.svg", VehicleStatus.AVAILABLE,
                List.of("/assets/vehicles/car-ev.svg"));

        createVehicle("Honda", "City ZX Hybrid", "DL-01-VH-1004", VehicleCategory.CAR,
                FuelType.HYBRID, TransmissionType.AUTOMATIC, 5, "27.1 km/l",
                "3200.00", "6000.00", delHub,
                "Refined e:HEV hybrid sedan delivering exceptional fuel efficiency and ADAS safety suite for city & intercity rides.",
                "/assets/vehicles/car-sedan.svg", VehicleStatus.AVAILABLE,
                List.of("/assets/vehicles/car-sedan.svg"));

        createVehicle("Royal Enfield", "Interceptor 650", "KA-01-VH-2001", VehicleCategory.BIKE,
                FuelType.PETROL, TransmissionType.MANUAL, 2, "24.0 km/l",
                "1800.00", "4000.00", blrHub,
                "Classic parallel-twin roadster with smooth 6-speed gearbox, dual-channel ABS, and touring ergonomics.",
                "/assets/vehicles/bike-cruiser.svg", VehicleStatus.AVAILABLE,
                List.of("/assets/vehicles/bike-cruiser.svg"));

        createVehicle("Kawasaki", "Ninja 400", "MH-02-VH-2002", VehicleCategory.BIKE,
                FuelType.PETROL, TransmissionType.MANUAL, 2, "26.5 km/l",
                "2400.00", "5000.00", mumHub,
                "Lightweight twin-cylinder sportbike engineered for crisp handling, responsive torque, and weekend canyon runs.",
                "/assets/vehicles/bike-sport.svg", VehicleStatus.AVAILABLE,
                List.of("/assets/vehicles/bike-sport.svg"));

        Vehicle ktm = createVehicle("KTM", "390 Adventure", "KA-01-VH-2003", VehicleCategory.BIKE,
                FuelType.PETROL, TransmissionType.MANUAL, 2, "28.0 km/l",
                "2100.00", "4500.00", blrAir,
                "Long-travel suspension adventure tourer equipped with traction control, quickshifter, and TFT navigation.",
                "/assets/vehicles/bike-cruiser.svg", VehicleStatus.MAINTENANCE,
                List.of("/assets/vehicles/bike-cruiser.svg"));

        Vehicle ather = createVehicle("Ather", "450X Pro", "KA-01-VH-3001", VehicleCategory.SCOOTER,
                FuelType.ELECTRIC, TransmissionType.AUTOMATIC, 2, "150 km/charge",
                "850.00", "2000.00", blrHub,
                "Smart electric city scooter with touchscreen dashboard, Warp mode acceleration, and onboard navigation.",
                "/assets/vehicles/scooter-ev.svg", VehicleStatus.AVAILABLE,
                List.of("/assets/vehicles/scooter-ev.svg"));

        createVehicle("Vespa", "SXL 150", "MH-02-VH-3002", VehicleCategory.SCOOTER,
                FuelType.PETROL, TransmissionType.AUTOMATIC, 2, "45.0 km/l",
                "750.00", "1500.00", mumHub,
                "Iconic Italian monocoque steel scooter offering agile urban commuting with ABS and under-seat storage.",
                "/assets/vehicles/scooter-classic.svg", VehicleStatus.AVAILABLE,
                List.of("/assets/vehicles/scooter-classic.svg"));

        createVehicle("Honda", "Activa 6G Smart", "DL-01-VH-3003", VehicleCategory.SCOOTER,
                FuelType.PETROL, TransmissionType.AUTOMATIC, 2, "52.0 km/l",
                "550.00", "1000.00", delHub,
                "Reliable everyday urban scooter with silent start, keyless smart fob, and telescopic front suspension.",
                "/assets/vehicles/scooter-classic.svg", VehicleStatus.AVAILABLE,
                List.of("/assets/vehicles/scooter-classic.svg"));

        createVehicle("Tata", "Nexon EV Max", "KA-01-VH-1005", VehicleCategory.CAR,
                FuelType.ELECTRIC, TransmissionType.AUTOMATIC, 5, "437 km/charge",
                "3900.00", "8000.00", blrHub,
                "Practical electric SUV with a spacious cabin, fast charging, connected features, and a smooth city ride.",
                "/assets/vehicles/car-ev.svg", VehicleStatus.AVAILABLE,
                List.of("/assets/vehicles/car-ev.svg"));

        createVehicle("Mahindra", "XUV700 AX7", "KA-01-VH-1006", VehicleCategory.CAR,
                FuelType.DIESEL, TransmissionType.AUTOMATIC, 7, "16.5 km/l",
                "4600.00", "9000.00", blrAir,
                "Feature-rich seven-seater SUV with panoramic skyroof, ADAS safety, and comfortable long-distance touring.",
                "/assets/vehicles/car-suv.svg", VehicleStatus.AVAILABLE,
                List.of("/assets/vehicles/car-suv.svg"));

        createVehicle("Yamaha", "MT-15 V2", "KA-01-VH-2004", VehicleCategory.BIKE,
                FuelType.PETROL, TransmissionType.MANUAL, 2, "48.0 km/l",
                "1200.00", "3000.00", blrHub,
                "Lightweight street motorcycle with agile handling, LED lighting, and an economical liquid-cooled engine.",
                "/assets/vehicles/bike-sport.svg", VehicleStatus.AVAILABLE,
                List.of("/assets/vehicles/bike-sport.svg"));

        createVehicle("TVS", "Apache RTR 200", "DL-01-VH-2005", VehicleCategory.BIKE,
                FuelType.PETROL, TransmissionType.MANUAL, 2, "38.0 km/l",
                "1100.00", "2800.00", delHub,
                "Sporty commuter bike with ride modes, dual-channel ABS, and a responsive engine for city routes.",
                "/assets/vehicles/bike-sport.svg", VehicleStatus.INACTIVE,
                List.of("/assets/vehicles/bike-sport.svg"));

        createVehicle("Ola", "S1 Pro Gen 2", "MH-02-VH-3003", VehicleCategory.SCOOTER,
                FuelType.ELECTRIC, TransmissionType.AUTOMATIC, 2, "195 km/charge",
                "950.00", "2200.00", mumHub,
                "Connected electric scooter with long range, multiple ride modes, navigation, and a spacious under-seat bay.",
                "/assets/vehicles/scooter-ev.svg", VehicleStatus.AVAILABLE,
                List.of("/assets/vehicles/scooter-ev.svg"));

        Coupon welcome = createCoupon("WELCOME15", "15% off on your rental (up to 1500)", DiscountType.PERCENTAGE,
                "15.00", "1500.00", "1500.00", LocalDate.now().minusMonths(1), LocalDate.now().plusYears(1), 500, 1);
        createCoupon("DRIVE500", "Flat 500 off on bookings above 3000", DiscountType.FIXED,
                "500.00", "3000.00", "500.00", LocalDate.now().minusMonths(1), LocalDate.now().plusYears(1), 250, 0);
        createCoupon("WEEKEND20", "20% off weekend luxury rides (max 2500)", DiscountType.PERCENTAGE,
                "20.00", "5000.00", "2500.00", LocalDate.now().minusMonths(1), LocalDate.now().plusYears(1), 100, 0);

        // Historical completed booking
        Booking b1 = new Booking();
        b1.setBookingReference("VH-2026-1001");
        b1.setCustomer(rohan);
        b1.setVehicle(bmw);
        b1.setPickupLocation(blrHub);
        b1.setReturnLocation(blrHub);
        b1.setPickupDate(LocalDate.now().minusDays(25));
        b1.setReturnDate(LocalDate.now().minusDays(23));
        b1.setTotalDays(3);
        b1.setDailyRateSnapshot(new BigDecimal("6500.00"));
        b1.setSecurityDepositSnapshot(new BigDecimal("15000.00"));
        b1.setBaseAmount(new BigDecimal("19500.00"));
        b1.setDiscountAmount(new BigDecimal("1500.00"));
        b1.setTaxAmount(new BigDecimal("3240.00"));
        b1.setFinalAmount(new BigDecimal("21240.00"));
        b1.setStatus(BookingStatus.COMPLETED);
        b1.setNotes("Weekend highway drive");
        b1 = bookingRepository.save(b1);

        BookingCoupon bc1 = new BookingCoupon();
        bc1.setBooking(b1);
        bc1.setCoupon(welcome);
        bc1.setCouponCodeSnapshot("WELCOME15");
        bc1.setDiscountApplied(new BigDecimal("1500.00"));
        bookingCouponRepository.save(bc1);

        Payment p1 = new Payment();
        p1.setTransactionId("TXN-VH-20261110-001");
        p1.setBooking(b1);
        p1.setCustomer(rohan);
        p1.setPaymentMethod(PaymentMethod.UPI);
        p1.setPaymentReferenceMasked("UPI: rohan@okicici");
        p1.setRentalAmount(new BigDecimal("21240.00"));
        p1.setDepositAmount(new BigDecimal("15000.00"));
        p1.setTotalPaid(new BigDecimal("36240.00"));
        p1.setStatus(PaymentStatus.SUCCESS);
        p1.setDepositStatus(DepositStatus.RELEASED);
        p1.setRefundStatus(RefundStatus.NONE);
        p1.setPaidAt(Instant.now().minusSeconds(86400L * 26));
        p1 = paymentRepository.save(p1);

        Invoice inv1 = new Invoice();
        inv1.setInvoiceNumber("INV-2026-1001");
        inv1.setBooking(b1);
        inv1.setPayment(p1);
        inv1.setSubtotal(new BigDecimal("19500.00"));
        inv1.setDiscountAmount(new BigDecimal("1500.00"));
        inv1.setTaxAmount(new BigDecimal("3240.00"));
        inv1.setDepositAmount(new BigDecimal("15000.00"));
        inv1.setTotalAmount(new BigDecimal("36240.00"));
        inv1.setBillingName(rohan.getFullName());
        inv1.setBillingEmail(rohan.getEmail());
        inv1.setBillingAddress(rohan.getAddress());
        invoiceRepository.save(inv1);

        // Upcoming confirmed booking
        Booking b2 = new Booking();
        b2.setBookingReference("VH-2026-1002");
        b2.setCustomer(priya);
        b2.setVehicle(ather);
        b2.setPickupLocation(blrHub);
        b2.setReturnLocation(blrAir);
        b2.setPickupDate(LocalDate.now().plusDays(10));
        b2.setReturnDate(LocalDate.now().plusDays(12));
        b2.setTotalDays(3);
        b2.setDailyRateSnapshot(new BigDecimal("850.00"));
        b2.setSecurityDepositSnapshot(new BigDecimal("2000.00"));
        b2.setBaseAmount(new BigDecimal("2550.00"));
        b2.setDiscountAmount(BigDecimal.ZERO);
        b2.setTaxAmount(new BigDecimal("459.00"));
        b2.setFinalAmount(new BigDecimal("3009.00"));
        b2.setStatus(BookingStatus.CONFIRMED);
        b2.setNotes("City commute & airport drop");
        b2 = bookingRepository.save(b2);

        Payment p2 = new Payment();
        p2.setTransactionId("TXN-VH-20261205-002");
        p2.setBooking(b2);
        p2.setCustomer(priya);
        p2.setPaymentMethod(PaymentMethod.CARD);
        p2.setPaymentReferenceMasked("CARD: **** 4242");
        p2.setRentalAmount(new BigDecimal("3009.00"));
        p2.setDepositAmount(new BigDecimal("2000.00"));
        p2.setTotalPaid(new BigDecimal("5009.00"));
        p2.setStatus(PaymentStatus.SUCCESS);
        p2.setDepositStatus(DepositStatus.HELD);
        p2.setRefundStatus(RefundStatus.NONE);
        p2.setPaidAt(Instant.now().minusSeconds(86400L * 2));
        p2 = paymentRepository.save(p2);

        Invoice inv2 = new Invoice();
        inv2.setInvoiceNumber("INV-2026-1002");
        inv2.setBooking(b2);
        inv2.setPayment(p2);
        inv2.setSubtotal(new BigDecimal("2550.00"));
        inv2.setDiscountAmount(BigDecimal.ZERO);
        inv2.setTaxAmount(new BigDecimal("459.00"));
        inv2.setDepositAmount(new BigDecimal("2000.00"));
        inv2.setTotalAmount(new BigDecimal("5009.00"));
        inv2.setBillingName(priya.getFullName());
        inv2.setBillingEmail(priya.getEmail());
        inv2.setBillingAddress(priya.getAddress());
        invoiceRepository.save(inv2);

        // Additional demonstration bookings covering every lifecycle state.
        Booking b3 = createDemoBooking("VH-2026-1003", rohan, vehicle("KA-01-VH-1002"), blrAir, blrHub,
                LocalDate.now().minusDays(42), LocalDate.now().minusDays(40), BookingStatus.COMPLETED,
                PaymentStatus.SUCCESS, PaymentMethod.CARD, "CARD: **** 1881", "Family weekend getaway");
        Booking b4 = createDemoBooking("VH-2026-1004", priya, vehicle("MH-02-VH-1003"), mumHub, mumHub,
                LocalDate.now().plusDays(18), LocalDate.now().plusDays(20), BookingStatus.CONFIRMED,
                PaymentStatus.SUCCESS, PaymentMethod.UPI, "UPI: priya@okaxis", "Mumbai coastal drive");
        createDemoBooking("VH-2026-1005", neha, vehicle("DL-01-VH-1004"), delHub, delHub,
                LocalDate.now().plusDays(6), LocalDate.now().plusDays(8), BookingStatus.PENDING_PAYMENT,
                PaymentStatus.PENDING, PaymentMethod.NET_BANKING, "NET_BANKING: HDFC Bank", "Office travel");
        Booking b6 = createDemoBooking("VH-2026-1006", ananya, vehicle("KA-01-VH-2001"), blrHub, blrHub,
                LocalDate.now().minusDays(14), LocalDate.now().minusDays(12), BookingStatus.CANCELLED,
                PaymentStatus.REFUNDED, PaymentMethod.UPI, "UPI: ananya@ybl", "Plans changed");
        Booking b7 = createDemoBooking("VH-2026-1007", vikram, vehicle("MH-02-VH-2002"), mumHub, mumHub,
                LocalDate.now().minusDays(65), LocalDate.now().minusDays(63), BookingStatus.COMPLETED,
                PaymentStatus.SUCCESS, PaymentMethod.CARD, "CARD: **** 7722", "Weekend ride");
        createDemoBooking("VH-2026-1008", kavya, vehicle("MH-02-VH-3002"), mumHub, mumHub,
                LocalDate.now().plusDays(15), LocalDate.now().plusDays(17), BookingStatus.CONFIRMED,
                PaymentStatus.SUCCESS, PaymentMethod.UPI, "UPI: kavya@okicici", "City errands");
        createDemoBooking("VH-2026-1009", rohit, vehicle("DL-01-VH-3003"), delHub, delHub,
                LocalDate.now().plusDays(32), LocalDate.now().plusDays(35), BookingStatus.PENDING_PAYMENT,
                PaymentStatus.FAILED, PaymentMethod.CARD, "CARD: **** 6060", "Awaiting payment retry");
        Booking b10 = createDemoBooking("VH-2026-1010", simran, vehicle("KA-01-VH-1005"), blrHub, blrAir,
                LocalDate.now().minusDays(22), LocalDate.now().minusDays(20), BookingStatus.COMPLETED,
                PaymentStatus.SUCCESS, PaymentMethod.NET_BANKING, "NET_BANKING: ICICI Bank", "Airport transfer");
        Booking b11 = createDemoBooking("VH-2026-1011", neha, vehicle("KA-01-VH-1006"), blrAir, blrAir,
                LocalDate.now().minusDays(80), LocalDate.now().minusDays(77), BookingStatus.COMPLETED,
                PaymentStatus.SUCCESS, PaymentMethod.CARD, "CARD: **** 9090", "Family holiday");
        createDemoBooking("VH-2026-1012", ananya, vehicle("KA-01-VH-2004"), blrHub, blrHub,
                LocalDate.now().plusDays(25), LocalDate.now().plusDays(27), BookingStatus.CONFIRMED,
                PaymentStatus.SUCCESS, PaymentMethod.UPI, "UPI: ananya@upi", "Daily commute");

        createDemoReview(b3, rohan, 5, "Comfortable family SUV", "Clean vehicle, smooth pickup, and plenty of room for luggage.");
        createDemoReview(b7, vikram, 4, "Fun weekend motorcycle", "The bike was responsive and well maintained throughout the trip.");
        createDemoReview(b10, simran, 5, "Easy airport transfer", "Excellent vehicle condition and a very convenient pickup hub.");
        createDemoReview(b11, neha, 4, "Spacious road trip car", "Comfortable on highways with a helpful and clear booking process.");

        // Maintenance record
        Maintenance m1 = new Maintenance();
        m1.setVehicle(ktm);
        m1.setMaintenanceType("Periodic 10,000 km Service");
        m1.setDescription("Chain sprocket replacement, brake pad check, engine oil and fork seal inspection.");
        m1.setServiceCenter("KTM Pro Service Bengaluru");
        m1.setCost(new BigDecimal("6450.00"));
        m1.setStartDate(LocalDate.now().minusDays(1));
        m1.setEndDate(LocalDate.now().plusDays(5));
        m1.setStatus(MaintenanceStatus.IN_PROGRESS);
        m1.setCreatedBy(admin);
        maintenanceRepository.save(m1);

        // Inspections for completed booking b1
        Inspection inspPickup = new Inspection();
        inspPickup.setBooking(b1);
        inspPickup.setVehicle(bmw);
        inspPickup.setInspector(admin);
        inspPickup.setInspectionType(InspectionType.PICKUP);
        inspPickup.setFuelLevel("100% Full");
        inspPickup.setOdometerReading(14210);
        inspPickup.setExteriorCondition("Clean, zero scratches");
        inspPickup.setInteriorCondition("Spotless leather cabin");
        inspPickup.setDamageNotes("No pre-existing damage");
        inspPickup.setExtraCharges(BigDecimal.ZERO);
        inspectionRepository.save(inspPickup);

        Inspection inspReturn = new Inspection();
        inspReturn.setBooking(b1);
        inspReturn.setVehicle(bmw);
        inspReturn.setInspector(admin);
        inspReturn.setInspectionType(InspectionType.RETURN);
        inspReturn.setFuelLevel("100% Full");
        inspReturn.setOdometerReading(14580);
        inspReturn.setExteriorCondition("Clean, intact alloys");
        inspReturn.setInteriorCondition("Clean interior");
        inspReturn.setDamageNotes("Returned in excellent condition");
        inspReturn.setExtraCharges(BigDecimal.ZERO);
        inspectionRepository.save(inspReturn);

        // Review for completed booking b1
        Review r1 = new Review();
        r1.setBooking(b1);
        r1.setCustomer(rohan);
        r1.setVehicle(bmw);
        r1.setRating(5);
        r1.setTitle("Effortless highway cruiser");
        r1.setComment("The BMW 330i was spotless at pickup and handled wonderfully on the expressway. Invoice and deposit release were seamless.");
        reviewRepository.save(r1);
    }

    private User createUser(String name, String email, String rawPass, String phone, String license, String address, Role role) {
        User u = new User();
        u.setFullName(name);
        u.setEmail(email);
        u.setPasswordHash(passwordEncoder.encode(rawPass));
        u.setPhone(phone);
        u.setDriverLicenseNumber(license);
        u.setAddress(address);
        u.setRole(role);
        u.setActive(true);
        return userRepository.save(u);
    }

    private void ensureDemoUsers() {
        ensureUser("Arjun Mehta (Admin)", "admin@vehiclehub.com", "Admin@123",
                "+91-98000-00001", "DL-ADM-2026001", "VehicleHub HQ, Bengaluru", Role.ADMIN);
        ensureUser("Rohan Sharma", "rohan@example.com", "Customer@123",
                "+91-98111-22334", "KA01-20210045891", "14 Indiranagar 100ft Rd, Bengaluru", Role.CUSTOMER);
        ensureUser("Priya Nair", "priya@example.com", "Customer@123",
                "+91-98222-33445", "MH02-20220078123", "22 Pali Hill, Bandra, Mumbai", Role.CUSTOMER);
        ensureUser("Neha Kapoor", "neha@example.com", "Customer@123",
                "+91-98333-44556", "DL04-20230091234", "8 Koramangala 5th Block, Bengaluru", Role.CUSTOMER);
        ensureUser("Ananya Iyer", "ananya@example.com", "Customer@123",
                "+91-98444-55667", "TN09-20240123456", "16 Adyar Main Road, Chennai", Role.CUSTOMER);
        ensureUser("Vikram Singh", "vikram@example.com", "Customer@123",
                "+91-98555-66778", "RJ14-20221234567", "41 C Scheme, Jaipur", Role.CUSTOMER);
        ensureUser("Kavya Rao", "kavya@example.com", "Customer@123",
                "+91-98666-77889", "TS08-20239876543", "12 Jubilee Hills, Hyderabad", Role.CUSTOMER);
        ensureUser("Rohit Deshmukh", "rohit@example.com", "Customer@123",
                "+91-98777-88990", "MH12-20234567890", "19 Kalyani Nagar, Pune", Role.CUSTOMER);
        ensureUser("Simran Kaur", "simran@example.com", "Customer@123",
                "+91-98888-99001", "PB10-20235678901", "7 Sector 17, Chandigarh", Role.CUSTOMER);
    }

    private void ensureUser(String name, String email, String rawPass, String phone, String license,
                            String address, Role role) {
        if (userRepository.existsByEmailIgnoreCase(email)) {
            return;
        }
        createUser(name, email, rawPass, phone, license, address, role);
    }

    private Location createLocation(String name, String city, String address, String phone) {
        Location l = new Location();
        l.setName(name);
        l.setCity(city);
        l.setAddress(address);
        l.setPhone(phone);
        l.setActive(true);
        return locationRepository.save(l);
    }

    private Vehicle createVehicle(String brand, String model, String regNo, VehicleCategory category,
                                  FuelType fuelType, TransmissionType transmission, int seats, String mileage,
                                  String pricePerDay, String deposit, Location location, String description,
                                  String primaryImage, VehicleStatus status, List<String> imageUrls) {
        Vehicle v = new Vehicle();
        v.setBrand(brand);
        v.setModel(model);
        v.setRegistrationNumber(regNo);
        v.setCategory(category);
        v.setFuelType(fuelType);
        v.setTransmission(transmission);
        v.setSeatingCapacity(seats);
        v.setMileage(mileage);
        v.setPricePerDay(new BigDecimal(pricePerDay));
        v.setSecurityDeposit(new BigDecimal(deposit));
        v.setLocation(location);
        v.setDescription(description);
        v.setPrimaryImageUrl(primaryImage);
        v.setStatus(status);
        for (int i = 0; i < imageUrls.size(); i++) {
            VehicleImage img = new VehicleImage();
            img.setVehicle(v);
            img.setImageUrl(imageUrls.get(i));
            img.setCaption(i == 0 ? "Primary View" : "Gallery View " + (i + 1));
            img.setPrimary(i == 0);
            img.setSortOrder(i + 1);
            v.getImages().add(img);
        }
        return vehicleRepository.save(v);
    }

    private Coupon createCoupon(String code, String description, DiscountType type, String value,
                                String minBooking, String maxDiscount, LocalDate from, LocalDate until,
                                int usageLimit, int usedCount) {
        Coupon c = new Coupon();
        c.setCode(code);
        c.setDescription(description);
        c.setDiscountType(type);
        c.setDiscountValue(new BigDecimal(value));
        c.setMinBookingAmount(new BigDecimal(minBooking));
        c.setMaxDiscountAmount(new BigDecimal(maxDiscount));
        c.setValidFrom(from);
        c.setValidUntil(until);
        c.setUsageLimit(usageLimit);
        c.setUsedCount(usedCount);
        c.setActive(true);
        return couponRepository.save(c);
    }

    private Vehicle vehicle(String registrationNumber) {
        return vehicleRepository.findByRegistrationNumberIgnoreCase(registrationNumber)
                .orElseThrow(() -> new IllegalStateException("Demo vehicle missing: " + registrationNumber));
    }

    private Booking createDemoBooking(String reference, User customer, Vehicle vehicle, Location pickup,
                                      Location returnLocation, LocalDate pickupDate, LocalDate returnDate,
                                      BookingStatus status, PaymentStatus paymentStatus, PaymentMethod method,
                                      String paymentReference, String notes) {
        int days = (int) (returnDate.toEpochDay() - pickupDate.toEpochDay() + 1);
        BigDecimal base = vehicle.getPricePerDay().multiply(BigDecimal.valueOf(days));
        BigDecimal tax = base.multiply(new BigDecimal("0.18")).setScale(2, java.math.RoundingMode.HALF_UP);
        BigDecimal rental = base.add(tax).setScale(2, java.math.RoundingMode.HALF_UP);

        Booking booking = new Booking();
        booking.setBookingReference(reference);
        booking.setCustomer(customer);
        booking.setVehicle(vehicle);
        booking.setPickupLocation(pickup);
        booking.setReturnLocation(returnLocation);
        booking.setPickupDate(pickupDate);
        booking.setReturnDate(returnDate);
        booking.setTotalDays(days);
        booking.setDailyRateSnapshot(vehicle.getPricePerDay());
        booking.setSecurityDepositSnapshot(vehicle.getSecurityDeposit());
        booking.setBaseAmount(base);
        booking.setDiscountAmount(BigDecimal.ZERO);
        booking.setTaxAmount(tax);
        booking.setFinalAmount(rental);
        booking.setStatus(status);
        booking.setRefundAmount(paymentStatus == PaymentStatus.REFUNDED ? rental.add(vehicle.getSecurityDeposit()) : BigDecimal.ZERO);
        booking.setCancellationReason(status == BookingStatus.CANCELLED ? "Customer travel plan changed" : null);
        booking.setCancelledAt(status == BookingStatus.CANCELLED ? Instant.now().minusSeconds(86400L * 5) : null);
        booking.setNotes(notes);
        Booking saved = bookingRepository.save(booking);

        Payment payment = new Payment();
        payment.setTransactionId("TXN-VH-" + reference.substring(reference.length() - 4));
        payment.setBooking(saved);
        payment.setCustomer(customer);
        payment.setPaymentMethod(method);
        payment.setPaymentReferenceMasked(paymentReference);
        payment.setRentalAmount(rental);
        payment.setDepositAmount(vehicle.getSecurityDeposit());
        payment.setTotalPaid(paymentStatus == PaymentStatus.SUCCESS || paymentStatus == PaymentStatus.REFUNDED
                ? rental.add(vehicle.getSecurityDeposit()) : BigDecimal.ZERO);
        payment.setStatus(paymentStatus);
        payment.setDepositStatus(paymentStatus == PaymentStatus.SUCCESS ? DepositStatus.HELD
                : paymentStatus == PaymentStatus.REFUNDED ? DepositStatus.RELEASED : DepositStatus.NOT_COLLECTED);
        payment.setRefundStatus(paymentStatus == PaymentStatus.REFUNDED ? RefundStatus.PROCESSED : RefundStatus.NONE);
        payment.setRefundAmount(paymentStatus == PaymentStatus.REFUNDED ? saved.getRefundAmount() : BigDecimal.ZERO);
        payment.setFailureReason(paymentStatus == PaymentStatus.FAILED ? "Demonstration bank decline" : null);
        payment.setPaidAt(paymentStatus == PaymentStatus.SUCCESS || paymentStatus == PaymentStatus.REFUNDED
                ? Instant.now().minusSeconds(86400L * 4) : null);
        Payment savedPayment = paymentRepository.save(payment);

        if (paymentStatus == PaymentStatus.SUCCESS || paymentStatus == PaymentStatus.REFUNDED) {
            Invoice invoice = new Invoice();
            invoice.setInvoiceNumber("INV-2026-" + reference.substring(reference.length() - 4));
            invoice.setBooking(saved);
            invoice.setPayment(savedPayment);
            invoice.setSubtotal(base);
            invoice.setDiscountAmount(BigDecimal.ZERO);
            invoice.setTaxAmount(tax);
            invoice.setDepositAmount(vehicle.getSecurityDeposit());
            invoice.setTotalAmount(savedPayment.getTotalPaid());
            invoice.setBillingName(customer.getFullName());
            invoice.setBillingEmail(customer.getEmail());
            invoice.setBillingAddress(customer.getAddress());
            invoiceRepository.save(invoice);
        }
        return saved;
    }

    private void createDemoReview(Booking booking, User customer, int rating, String title, String comment) {
        Review review = new Review();
        review.setBooking(booking);
        review.setCustomer(customer);
        review.setVehicle(booking.getVehicle());
        review.setRating(rating);
        review.setTitle(title);
        review.setComment(comment);
        reviewRepository.save(review);
    }
}
