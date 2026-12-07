package com.vehiclehub.service;

import com.vehiclehub.dto.admin.RevenueReportResponse;
import com.vehiclehub.dto.admin.RevenueReportResponse.ReportRowDTO;
import com.vehiclehub.exception.BadRequestException;
import com.vehiclehub.model.Booking;
import com.vehiclehub.model.Maintenance;
import com.vehiclehub.model.enums.BookingStatus;
import com.vehiclehub.repository.BookingRepository;
import com.vehiclehub.repository.MaintenanceRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Service
public class ReportService {

    private final BookingRepository bookingRepository;
    private final MaintenanceRepository maintenanceRepository;

    public ReportService(BookingRepository bookingRepository, MaintenanceRepository maintenanceRepository) {
        this.bookingRepository = bookingRepository;
        this.maintenanceRepository = maintenanceRepository;
    }

    @Transactional(readOnly = true)
    public RevenueReportResponse generateRevenueReport(LocalDate fromDate, LocalDate toDate) {
        LocalDate from = fromDate != null ? fromDate : LocalDate.now().minusMonths(3);
        LocalDate to = toDate != null ? toDate : LocalDate.now().plusMonths(3);
        if (to.isBefore(from)) {
            throw new BadRequestException("End date cannot be before start date.");
        }

        List<Booking> bookings = bookingRepository.findAllDetailed().stream()
                .filter(b -> !b.getPickupDate().isBefore(from) && !b.getPickupDate().isAfter(to))
                .toList();

        long confirmedOrCompleted = bookings.stream()
                .filter(b -> b.getStatus() == BookingStatus.CONFIRMED || b.getStatus() == BookingStatus.COMPLETED)
                .count();
        long cancelled = bookings.stream()
                .filter(b -> b.getStatus() == BookingStatus.CANCELLED)
                .count();

        BigDecimal grossRental = BigDecimal.ZERO;
        BigDecimal totalDiscounts = BigDecimal.ZERO;
        BigDecimal totalTax = BigDecimal.ZERO;
        BigDecimal totalRefunds = BigDecimal.ZERO;

        for (Booking b : bookings) {
            if (b.getStatus() == BookingStatus.CONFIRMED || b.getStatus() == BookingStatus.COMPLETED) {
                grossRental = grossRental.add(b.getBaseAmount());
                totalDiscounts = totalDiscounts.add(b.getDiscountAmount());
                totalTax = totalTax.add(b.getTaxAmount());
            } else if (b.getStatus() == BookingStatus.CANCELLED && b.getRefundAmount().compareTo(BigDecimal.ZERO) > 0) {
                grossRental = grossRental.add(b.getFinalAmount());
                totalRefunds = totalRefunds.add(b.getRefundAmount());
            }
        }

        BigDecimal netRentalRevenue = grossRental.subtract(totalDiscounts).add(totalTax).subtract(totalRefunds).max(BigDecimal.ZERO);

        List<Maintenance> maintList = maintenanceRepository.findAllDetailed().stream()
                .filter(m -> !m.getStartDate().isBefore(from) && !m.getStartDate().isAfter(to))
                .toList();
        BigDecimal maintenanceCost = maintList.stream()
                .map(Maintenance::getCost)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal netProfit = netRentalRevenue.subtract(maintenanceCost);

        List<ReportRowDTO> rows = bookings.stream()
                .map(b -> new ReportRowDTO(
                        b.getBookingReference(),
                        b.getCustomer().getFullName(),
                        b.getVehicle().getBrand() + " " + b.getVehicle().getModel(),
                        b.getVehicle().getCategory().name(),
                        b.getPickupDate(),
                        b.getReturnDate(),
                        b.getStatus().name(),
                        b.getBaseAmount(),
                        b.getDiscountAmount(),
                        b.getTaxAmount(),
                        b.getFinalAmount(),
                        b.getRefundAmount()
                ))
                .toList();

        return new RevenueReportResponse(
                from,
                to,
                bookings.size(),
                confirmedOrCompleted,
                cancelled,
                grossRental,
                totalDiscounts,
                totalTax,
                totalRefunds,
                netRentalRevenue,
                maintenanceCost,
                netProfit,
                rows
        );
    }

    public String renderCsv(RevenueReportResponse report) {
        StringBuilder sb = new StringBuilder();
        sb.append("Booking Reference,Customer,Vehicle,Category,Pickup Date,Return Date,Status,Base Amount,Discount,Tax,Final Amount,Refund Amount\n");
        for (ReportRowDTO r : report.bookings()) {
            sb.append(csvEscape(r.bookingReference())).append(',')
              .append(csvEscape(r.customerName())).append(',')
              .append(csvEscape(r.vehicleName())).append(',')
              .append(csvEscape(r.category())).append(',')
              .append(r.pickupDate()).append(',')
              .append(r.returnDate()).append(',')
              .append(csvEscape(r.status())).append(',')
              .append(r.baseAmount()).append(',')
              .append(r.discountAmount()).append(',')
              .append(r.taxAmount()).append(',')
              .append(r.finalAmount()).append(',')
              .append(r.refundAmount()).append('\n');
        }
        return sb.toString();
    }

    private String csvEscape(String value) {
        if (value == null) return "";
        String escaped = value.replace("\"", "\"\"");
        return "\"" + escaped + "\"";
    }
}
