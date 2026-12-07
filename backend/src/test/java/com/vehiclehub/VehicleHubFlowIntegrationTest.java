package com.vehiclehub;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.vehiclehub.dto.auth.LoginRequest;
import com.vehiclehub.dto.booking.CancelBookingRequest;
import com.vehiclehub.dto.booking.CreateBookingRequest;
import com.vehiclehub.dto.inspection.InspectionRequest;
import com.vehiclehub.dto.maintenance.MaintenanceRequest;
import com.vehiclehub.dto.payment.ProcessPaymentRequest;
import com.vehiclehub.dto.review.ReviewRequest;
import com.vehiclehub.model.*;
import com.vehiclehub.model.enums.*;
import com.vehiclehub.repository.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class VehicleHubFlowIntegrationTest {

    @Autowired private MockMvc mockMvc;
    @Autowired private ObjectMapper objectMapper;
    @Autowired private UserRepository userRepository;
    @Autowired private LocationRepository locationRepository;
    @Autowired private VehicleRepository vehicleRepository;
    @Autowired private CouponRepository couponRepository;
    @Autowired private PasswordEncoder passwordEncoder;

    private Location hub;
    private Vehicle car;
    private Vehicle maintBike;

    @BeforeEach
    void seedTestData() {
        if (!userRepository.existsByEmailIgnoreCase("admin-flow@vehiclehub.com")) {
            User admin = new User();
            admin.setFullName("Flow Admin");
            admin.setEmail("admin-flow@vehiclehub.com");
            admin.setPasswordHash(passwordEncoder.encode("Admin@123"));
            admin.setPhone("9000000001");
            admin.setRole(Role.ADMIN);
            admin.setActive(true);
            userRepository.save(admin);
        }
        if (!userRepository.existsByEmailIgnoreCase("cust-flow@vehiclehub.com")) {
            User cust = new User();
            cust.setFullName("Flow Customer");
            cust.setEmail("cust-flow@vehiclehub.com");
            cust.setPasswordHash(passwordEncoder.encode("Cust@123"));
            cust.setPhone("9000000002");
            cust.setRole(Role.CUSTOMER);
            cust.setActive(true);
            userRepository.save(cust);
        }
        if (!userRepository.existsByEmailIgnoreCase("cust2-flow@vehiclehub.com")) {
            User cust2 = new User();
            cust2.setFullName("Second Customer");
            cust2.setEmail("cust2-flow@vehiclehub.com");
            cust2.setPasswordHash(passwordEncoder.encode("Cust@123"));
            cust2.setPhone("9000000003");
            cust2.setRole(Role.CUSTOMER);
            cust2.setActive(true);
            userRepository.save(cust2);
        }

        hub = locationRepository.findAll().stream().findFirst().orElseGet(() -> {
            Location l = new Location();
            l.setName("Test Central Hub");
            l.setCity("Bengaluru");
            l.setAddress("MG Road");
            l.setPhone("080-123456");
            l.setActive(true);
            return locationRepository.save(l);
        });

        car = vehicleRepository.findByRegistrationNumberIgnoreCase("KA-TEST-01").orElseGet(() -> {
            Vehicle v = new Vehicle();
            v.setBrand("BMW");
            v.setModel("330i");
            v.setRegistrationNumber("KA-TEST-01");
            v.setCategory(VehicleCategory.CAR);
            v.setFuelType(FuelType.PETROL);
            v.setTransmission(TransmissionType.AUTOMATIC);
            v.setSeatingCapacity(5);
            v.setMileage("15 km/l");
            v.setPricePerDay(new BigDecimal("5000.00"));
            v.setSecurityDeposit(new BigDecimal("10000.00"));
            v.setLocation(hub);
            v.setStatus(VehicleStatus.AVAILABLE);
            return vehicleRepository.save(v);
        });

        maintBike = vehicleRepository.findByRegistrationNumberIgnoreCase("KA-TEST-02").orElseGet(() -> {
            Vehicle v = new Vehicle();
            v.setBrand("KTM");
            v.setModel("390 Adv");
            v.setRegistrationNumber("KA-TEST-02");
            v.setCategory(VehicleCategory.BIKE);
            v.setFuelType(FuelType.PETROL);
            v.setTransmission(TransmissionType.MANUAL);
            v.setSeatingCapacity(2);
            v.setMileage("28 km/l");
            v.setPricePerDay(new BigDecimal("2000.00"));
            v.setSecurityDeposit(new BigDecimal("4000.00"));
            v.setLocation(hub);
            v.setStatus(VehicleStatus.MAINTENANCE);
            return vehicleRepository.save(v);
        });

        if (!couponRepository.existsByCodeIgnoreCase("TEST10")) {
            Coupon c = new Coupon();
            c.setCode("TEST10");
            c.setDescription("10% off");
            c.setDiscountType(DiscountType.PERCENTAGE);
            c.setDiscountValue(new BigDecimal("10.00"));
            c.setMinBookingAmount(new BigDecimal("1000.00"));
            c.setMaxDiscountAmount(new BigDecimal("2000.00"));
            c.setValidFrom(LocalDate.now().minusDays(5));
            c.setValidUntil(LocalDate.now().plusMonths(6));
            c.setUsageLimit(100);
            c.setUsedCount(0);
            c.setActive(true);
            couponRepository.save(c);
        }
    }

    private MockHttpSession loginAs(String email, String password, boolean admin) throws Exception {
        String url = admin ? "/api/auth/admin/login" : "/api/auth/login";
        MvcResult res = mockMvc.perform(post(url)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new LoginRequest(email, password))))
                .andExpect(status().isOk())
                .andReturn();
        return (MockHttpSession) res.getRequest().getSession(false);
    }

    @Test
    void fullBookingPaymentConflictInspectionReviewAndAdminReportFlow() throws Exception {
        MockHttpSession cust1Session = loginAs("cust-flow@vehiclehub.com", "Cust@123", false);
        MockHttpSession cust2Session = loginAs("cust2-flow@vehiclehub.com", "Cust@123", false);
        MockHttpSession adminSession = loginAs("admin-flow@vehiclehub.com", "Admin@123", true);

        // 1. Public vehicle search & filter
        mockMvc.perform(get("/api/vehicles").param("category", "CAR").param("keyword", "BMW"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(greaterThanOrEqualTo(1))))
                .andExpect(jsonPath("$[0].brand").value("BMW"));

        LocalDate pickup = LocalDate.now().plusDays(10);
        LocalDate ret = LocalDate.now().plusDays(11); // 2 days

        // 2. Maintenance vehicle booking rejected
        CreateBookingRequest maintReq = new CreateBookingRequest(
                maintBike.getId(), hub.getId(), hub.getId(), pickup, ret, null, "Test maint"
        );
        mockMvc.perform(post("/api/bookings")
                        .session(cust1Session)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(maintReq)))
                .andExpect(status().isConflict());

        // 3. Create booking with coupon TEST10 (2 days * 5000 = 10000 -> 10% = 1000 discount -> 9000 + 18% tax 1620 = 10620)
        CreateBookingRequest bookingReq = new CreateBookingRequest(
                car.getId(), hub.getId(), hub.getId(), pickup, ret, "TEST10", "Business trip"
        );
        MvcResult bookingRes = mockMvc.perform(post("/api/bookings")
                        .session(cust1Session)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(bookingReq)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("PENDING_PAYMENT"))
                .andExpect(jsonPath("$.totalDays").value(2))
                .andExpect(jsonPath("$.discountAmount").value(1000.0))
                .andExpect(jsonPath("$.finalAmount").value(10620.0))
                .andReturn();

        JsonNode bookingJson = objectMapper.readTree(bookingRes.getResponse().getContentAsString());
        long bookingId = bookingJson.get("id").asLong();

        // 4. Overlapping booking by customer 2 is blocked (409 Conflict)
        mockMvc.perform(post("/api/bookings")
                        .session(cust2Session)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(bookingReq)))
                .andExpect(status().isConflict());

        // 5. Simulated Payment FAILURE keeps booking PENDING_PAYMENT
        ProcessPaymentRequest failPay = new ProcessPaymentRequest(
                bookingId, PaymentMethod.UPI, "cust@okaxis", null, null, null,
                ProcessPaymentRequest.SimulationOutcome.FAILURE, "Insufficient balance"
        );
        mockMvc.perform(post("/api/payments/simulate")
                        .session(cust1Session)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(failPay)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("FAILED"));

        mockMvc.perform(get("/api/bookings/" + bookingId).session(cust1Session))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("PENDING_PAYMENT"));

        // 6. Simulated Payment SUCCESS confirms booking and generates invoice
        ProcessPaymentRequest okPay = new ProcessPaymentRequest(
                bookingId, PaymentMethod.CARD, null, "4242", "Flow Customer", null,
                ProcessPaymentRequest.SimulationOutcome.SUCCESS, null
        );
        mockMvc.perform(post("/api/payments/simulate")
                        .session(cust1Session)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(okPay)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("SUCCESS"))
                .andExpect(jsonPath("$.depositStatus").value("HELD"))
                .andExpect(jsonPath("$.paymentReferenceMasked").value("CARD: **** 4242 (Flow Customer)"));

        mockMvc.perform(post("/api/payments/simulate")
                        .session(cust1Session)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(okPay)))
                .andExpect(status().isConflict());

        mockMvc.perform(get("/api/invoices/booking/" + bookingId).session(cust1Session))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalAmount").value(20620.0));

        // 7. Admin records pickup inspection, completes booking, customer submits review
        InspectionRequest inspReq = new InspectionRequest(
                bookingId, InspectionType.PICKUP, "100%", 25000, "Clean", "Clean", "None", BigDecimal.ZERO
        );
        mockMvc.perform(post("/api/inspections")
                        .session(adminSession)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(inspReq)))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/admin/bookings/" + bookingId + "/complete").session(adminSession))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("COMPLETED"));

        ReviewRequest revReq = new ReviewRequest(bookingId, 5, "Great car", "Smooth and comfortable ride.");
        mockMvc.perform(post("/api/reviews")
                        .session(cust1Session)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(revReq)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.rating").value(5));

        // 8. Admin maintenance creation syncs vehicle status -> MAINTENANCE -> COMPLETED -> AVAILABLE
        MaintenanceRequest maintCreate = new MaintenanceRequest(
                car.getId(), "Oil Change", "Routine synthetic oil replacement", "BMW Service",
                new BigDecimal("4500.00"), LocalDate.now().plusDays(20), LocalDate.now().plusDays(21),
                MaintenanceStatus.IN_PROGRESS
        );
        MvcResult maintRes = mockMvc.perform(post("/api/admin/maintenance")
                        .session(adminSession)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(maintCreate)))
                .andExpect(status().isCreated())
                .andReturn();
        long maintId = objectMapper.readTree(maintRes.getResponse().getContentAsString()).get("id").asLong();

        mockMvc.perform(get("/api/vehicles/" + car.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("MAINTENANCE"));

        mockMvc.perform(patch("/api/admin/maintenance/" + maintId + "/status")
                        .session(adminSession)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"status\":\"COMPLETED\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("COMPLETED"));

        mockMvc.perform(get("/api/vehicles/" + car.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("AVAILABLE"));

        // 9. Admin dashboard & revenue report
        mockMvc.perform(get("/api/admin/dashboard").session(adminSession))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.completedBookings", greaterThanOrEqualTo(1)))
                .andExpect(jsonPath("$.totalRentalRevenue", greaterThan(0.0)));

        mockMvc.perform(get("/api/admin/reports/revenue").session(adminSession))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.netRentalRevenue", greaterThan(0.0)));

        // 10. Cancel a second booking with >= 2 days notice -> full refund
        LocalDate futureStart = LocalDate.now().plusDays(30);
        CreateBookingRequest b2Req = new CreateBookingRequest(
                car.getId(), hub.getId(), hub.getId(), futureStart, futureStart, null, "Cancel test"
        );
        MvcResult b2Res = mockMvc.perform(post("/api/bookings")
                        .session(cust2Session)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(b2Req)))
                .andExpect(status().isCreated())
                .andReturn();
        long b2Id = objectMapper.readTree(b2Res.getResponse().getContentAsString()).get("id").asLong();

        ProcessPaymentRequest b2Pay = new ProcessPaymentRequest(
                b2Id, PaymentMethod.NET_BANKING, null, null, null, "HDFC Bank",
                ProcessPaymentRequest.SimulationOutcome.SUCCESS, null
        );
        mockMvc.perform(post("/api/payments/simulate")
                        .session(cust2Session)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(b2Pay)))
                .andExpect(status().isOk());

        mockMvc.perform(post("/api/bookings/" + b2Id + "/cancel")
                        .session(cust2Session)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new CancelBookingRequest("Plans changed"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("CANCELLED"))
                .andExpect(jsonPath("$.refundAmount", greaterThan(0.0)));
    }
}
