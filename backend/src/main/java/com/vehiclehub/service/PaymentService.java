package com.vehiclehub.service;

import com.vehiclehub.dto.payment.PaymentResponse;
import com.vehiclehub.dto.payment.ProcessPaymentRequest;
import com.vehiclehub.exception.BadRequestException;
import com.vehiclehub.exception.ConflictException;
import com.vehiclehub.exception.ForbiddenException;
import com.vehiclehub.exception.ResourceNotFoundException;
import com.vehiclehub.model.Booking;
import com.vehiclehub.model.Payment;
import com.vehiclehub.model.enums.*;
import com.vehiclehub.repository.BookingRepository;
import com.vehiclehub.repository.PaymentRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.UUID;

@Service
public class PaymentService {

    private final PaymentRepository paymentRepository;
    private final BookingRepository bookingRepository;
    private final InvoiceService invoiceService;
    private final NotificationService notificationService;

    public PaymentService(
            PaymentRepository paymentRepository,
            BookingRepository bookingRepository,
            InvoiceService invoiceService,
            NotificationService notificationService
    ) {
        this.paymentRepository = paymentRepository;
        this.bookingRepository = bookingRepository;
        this.invoiceService = invoiceService;
        this.notificationService = notificationService;
    }

    @Transactional
    public PaymentResponse processSimulatedPayment(Long customerId, ProcessPaymentRequest request) {
        Booking booking = bookingRepository.findByIdForUpdate(request.bookingId())
                .orElseThrow(() -> new ResourceNotFoundException("Booking not found with id: " + request.bookingId()));
        booking.getCustomer().getFullName();
        booking.getVehicle().getBrand();

        if (!booking.getCustomer().getId().equals(customerId)) {
            throw new ForbiddenException("You can only pay for your own bookings.");
        }
        if (booking.getStatus() == BookingStatus.CONFIRMED || booking.getStatus() == BookingStatus.COMPLETED) {
            throw new ConflictException("This booking has already been paid and confirmed.");
        }
        if (booking.getStatus() == BookingStatus.CANCELLED) {
            throw new BadRequestException("Cancelled bookings cannot be paid.");
        }
        if (paymentRepository.findTopByBookingIdAndStatusOrderByCreatedAtDesc(booking.getId(), PaymentStatus.SUCCESS).isPresent()) {
            throw new ConflictException("A successful payment already exists for this booking.");
        }

        String maskedReference = buildMaskedReference(request);
        BigDecimal rentalAmount = booking.getFinalAmount();
        BigDecimal depositAmount = booking.getSecurityDepositSnapshot();
        BigDecimal totalPayable = rentalAmount.add(depositAmount);

        Payment payment = new Payment();
        payment.setTransactionId(generateTransactionId());
        payment.setBooking(booking);
        payment.setCustomer(booking.getCustomer());
        payment.setPaymentMethod(request.paymentMethod());
        payment.setPaymentReferenceMasked(maskedReference);
        payment.setRentalAmount(rentalAmount);
        payment.setDepositAmount(depositAmount);
        payment.setRefundStatus(RefundStatus.NONE);
        payment.setRefundAmount(BigDecimal.ZERO);

        if (request.simulateOutcome() == ProcessPaymentRequest.SimulationOutcome.SUCCESS) {
            payment.setTotalPaid(totalPayable);
            payment.setStatus(PaymentStatus.SUCCESS);
            payment.setDepositStatus(DepositStatus.HELD);
            payment.setPaidAt(Instant.now());

            Payment savedPayment = paymentRepository.save(payment);

            booking.setStatus(BookingStatus.CONFIRMED);
            bookingRepository.save(booking);

            invoiceService.createInvoiceForBooking(booking, savedPayment);
            notificationService.sendPaymentResult(booking, savedPayment);
            return PaymentResponse.from(savedPayment);
        } else {
            payment.setTotalPaid(BigDecimal.ZERO);
            payment.setStatus(PaymentStatus.FAILED);
            payment.setDepositStatus(DepositStatus.NOT_COLLECTED);
            payment.setFailureReason(
                    request.failureReason() != null && !request.failureReason().isBlank()
                            ? request.failureReason().trim()
                            : "Simulated payment failure (" + request.paymentMethod() + ")."
            );
            Payment savedPayment = paymentRepository.save(payment);
            // Booking remains PENDING_PAYMENT so customer can retry
            notificationService.sendPaymentResult(booking, savedPayment);
            return PaymentResponse.from(savedPayment);
        }
    }

    @Transactional(readOnly = true)
    public List<PaymentResponse> getMyPayments(Long customerId) {
        return paymentRepository.findByCustomerIdDetailed(customerId).stream()
                .map(PaymentResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<PaymentResponse> getAllPayments() {
        return paymentRepository.findAllDetailed().stream()
                .map(PaymentResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public PaymentResponse getPaymentReceipt(Long paymentId, Long requesterId, boolean isAdmin) {
        Payment payment = paymentRepository.findById(paymentId)
                .orElseThrow(() -> new ResourceNotFoundException("Payment not found with id: " + paymentId));
        if (!isAdmin && !payment.getCustomer().getId().equals(requesterId)) {
            throw new ForbiddenException("You do not have permission to view this receipt.");
        }
        payment.getBooking().getVehicle().getBrand();
        payment.getCustomer().getFullName();
        return PaymentResponse.from(payment);
    }

    @Transactional
    public PaymentResponse updateDepositStatus(Long paymentId, DepositStatus depositStatus) {
        Payment payment = paymentRepository.findById(paymentId)
                .orElseThrow(() -> new ResourceNotFoundException("Payment not found with id: " + paymentId));
        if (payment.getStatus() == PaymentStatus.FAILED || payment.getStatus() == PaymentStatus.PENDING) {
            throw new BadRequestException("Cannot change deposit status for an unsuccessful payment.");
        }
        payment.setDepositStatus(depositStatus);
        return PaymentResponse.from(paymentRepository.save(payment));
    }

    private String buildMaskedReference(ProcessPaymentRequest req) {
        return switch (req.paymentMethod()) {
            case UPI -> {
                if (req.upiId() == null || req.upiId().isBlank() || !req.upiId().contains("@")) {
                    throw new BadRequestException("Please provide a valid UPI ID (e.g. name@upi).");
                }
                yield "UPI: " + req.upiId().trim();
            }
            case CARD -> {
                if (req.cardLast4() == null || !req.cardLast4().matches("^[0-9]{4}$")) {
                    throw new BadRequestException("Please provide the last 4 digits of the simulated card.");
                }
                String holder = (req.cardHolderName() != null && !req.cardHolderName().isBlank())
                        ? " (" + req.cardHolderName().trim() + ")" : "";
                yield "CARD: **** " + req.cardLast4() + holder;
            }
            case NET_BANKING -> {
                if (req.bankName() == null || req.bankName().isBlank()) {
                    throw new BadRequestException("Please select a bank for Net Banking.");
                }
                yield "NET_BANKING: " + req.bankName().trim();
            }
        };
    }

    private String generateTransactionId() {
        String datePart = LocalDate.now().format(DateTimeFormatter.BASIC_ISO_DATE);
        String randomPart = UUID.randomUUID().toString().substring(0, 6).toUpperCase();
        return "TXN-VH-" + datePart + "-" + randomPart;
    }
}
