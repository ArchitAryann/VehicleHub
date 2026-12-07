package com.vehiclehub.service;

import com.vehiclehub.dto.admin.AdminDashboardResponse;
import com.vehiclehub.dto.admin.AdminDashboardResponse.MonthlyBookingTrendDTO;
import com.vehiclehub.dto.admin.AdminDashboardResponse.MonthlyMetricDTO;
import com.vehiclehub.dto.admin.AdminDashboardResponse.TopVehicleDTO;
import com.vehiclehub.dto.auth.AuthUserResponse;
import com.vehiclehub.exception.BadRequestException;
import com.vehiclehub.exception.ResourceNotFoundException;
import com.vehiclehub.model.Booking;
import com.vehiclehub.model.Payment;
import com.vehiclehub.model.User;
import com.vehiclehub.model.enums.BookingStatus;
import com.vehiclehub.model.enums.PaymentStatus;
import com.vehiclehub.model.enums.Role;
import com.vehiclehub.model.enums.VehicleStatus;
import com.vehiclehub.repository.BookingRepository;
import com.vehiclehub.repository.PaymentRepository;
import com.vehiclehub.repository.UserRepository;
import com.vehiclehub.repository.VehicleRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.YearMonth;
import java.time.ZoneId;
import java.util.*;

@Service
public class AdminService {

    private final UserRepository userRepository;
    private final VehicleRepository vehicleRepository;
    private final BookingRepository bookingRepository;
    private final PaymentRepository paymentRepository;

    public AdminService(
            UserRepository userRepository,
            VehicleRepository vehicleRepository,
            BookingRepository bookingRepository,
            PaymentRepository paymentRepository
    ) {
        this.userRepository = userRepository;
        this.vehicleRepository = vehicleRepository;
        this.bookingRepository = bookingRepository;
        this.paymentRepository = paymentRepository;
    }

    @Transactional(readOnly = true)
    public AdminDashboardResponse getDashboardStats() {
        long totalCustomers = userRepository.countByRole(Role.CUSTOMER);
        long totalVehicles = vehicleRepository.count();
        long availableVehicles = vehicleRepository.countByStatus(VehicleStatus.AVAILABLE);
        long maintenanceVehicles = vehicleRepository.countByStatus(VehicleStatus.MAINTENANCE);

        long totalBookings = bookingRepository.count();
        long activeBookings = bookingRepository.countByStatus(BookingStatus.CONFIRMED);
        long completedBookings = bookingRepository.countByStatus(BookingStatus.COMPLETED);
        long cancelledBookings = bookingRepository.countByStatus(BookingStatus.CANCELLED);
        long pendingPaymentBookings = bookingRepository.countByStatus(BookingStatus.PENDING_PAYMENT);

        BigDecimal totalRevenue = paymentRepository.calculateNetRentalRevenue();
        if (totalRevenue == null) {
            totalRevenue = BigDecimal.ZERO;
        }

        // Build last 6 months timeline
        List<YearMonth> months = new ArrayList<>();
        YearMonth current = YearMonth.now();
        for (int i = 5; i >= 0; i--) {
            months.add(current.minusMonths(i));
        }

        Map<YearMonth, BigDecimal> revenueByMonth = new LinkedHashMap<>();
        for (YearMonth m : months) {
            revenueByMonth.put(m, BigDecimal.ZERO);
        }

        List<Payment> allPayments = paymentRepository.findAllDetailed();
        for (Payment p : allPayments) {
            if (p.getStatus() == PaymentStatus.SUCCESS
                    || p.getStatus() == PaymentStatus.PARTIAL_REFUND
                    || p.getStatus() == PaymentStatus.REFUNDED) {
                if (p.getPaidAt() != null) {
                    YearMonth ym = YearMonth.from(p.getPaidAt().atZone(ZoneId.systemDefault()));
                    if (revenueByMonth.containsKey(ym)) {
                        BigDecimal rentalRefund = p.getRefundAmount().subtract(p.getDepositAmount()).max(BigDecimal.ZERO);
                        if (rentalRefund.compareTo(p.getRentalAmount()) > 0) {
                            rentalRefund = p.getRentalAmount();
                        }
                        BigDecimal net = p.getRentalAmount().subtract(rentalRefund);
                        revenueByMonth.put(ym, revenueByMonth.get(ym).add(net));
                    }
                }
            }
        }
        List<MonthlyMetricDTO> monthlyRevenue = revenueByMonth.entrySet().stream()
                .map(e -> new MonthlyMetricDTO(e.getKey().toString(), e.getValue()))
                .toList();

        Map<YearMonth, long[]> trendMap = new LinkedHashMap<>();
        for (YearMonth m : months) {
            trendMap.put(m, new long[3]); // [total, confirmedOrCompleted, cancelled]
        }
        List<Booking> allBookings = bookingRepository.findAllDetailed();
        for (Booking b : allBookings) {
            YearMonth ym = YearMonth.from(b.getPickupDate());
            if (trendMap.containsKey(ym)) {
                long[] counts = trendMap.get(ym);
                counts[0]++;
                if (b.getStatus() == BookingStatus.CONFIRMED || b.getStatus() == BookingStatus.COMPLETED) {
                    counts[1]++;
                } else if (b.getStatus() == BookingStatus.CANCELLED) {
                    counts[2]++;
                }
            }
        }
        List<MonthlyBookingTrendDTO> bookingTrends = trendMap.entrySet().stream()
                .map(e -> new MonthlyBookingTrendDTO(e.getKey().toString(), e.getValue()[0], e.getValue()[1], e.getValue()[2]))
                .toList();

        List<TopVehicleDTO> topVehicles = bookingRepository.findMostRentedVehicles().stream()
                .limit(5)
                .map(row -> new TopVehicleDTO((String) row[0], ((Number) row[1]).longValue()))
                .toList();

        Map<String, Long> categoryDistribution = new LinkedHashMap<>();
        categoryDistribution.put("CAR", 0L);
        categoryDistribution.put("BIKE", 0L);
        categoryDistribution.put("SCOOTER", 0L);
        for (Object[] row : vehicleRepository.countActiveVehiclesByCategory()) {
            categoryDistribution.put(row[0].toString(), ((Number) row[1]).longValue());
        }

        return new AdminDashboardResponse(
                totalCustomers,
                totalVehicles,
                availableVehicles,
                maintenanceVehicles,
                totalBookings,
                activeBookings,
                completedBookings,
                cancelledBookings,
                pendingPaymentBookings,
                totalRevenue,
                monthlyRevenue,
                bookingTrends,
                topVehicles,
                categoryDistribution
        );
    }

    @Transactional(readOnly = true)
    public List<AuthUserResponse> getAllCustomers() {
        return userRepository.findByRoleOrderByCreatedAtDesc(Role.CUSTOMER).stream()
                .map(AuthUserResponse::from)
                .toList();
    }

    @Transactional
    public AuthUserResponse updateCustomerActiveStatus(Long customerId, boolean active) {
        User user = userRepository.findById(customerId)
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found."));
        if (user.getRole() == Role.ADMIN) {
            throw new BadRequestException("Admin accounts cannot be modified from customer management.");
        }
        user.setActive(active);
        return AuthUserResponse.from(userRepository.save(user));
    }
}
