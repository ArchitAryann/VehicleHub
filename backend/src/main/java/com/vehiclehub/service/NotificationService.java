package com.vehiclehub.service;

import com.vehiclehub.model.Booking;
import com.vehiclehub.model.Payment;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;

/** Optional notifications. SMTP failures are logged and never break rental operations. */
@Service
public class NotificationService {

    private static final Logger log = LoggerFactory.getLogger(NotificationService.class);

    private final ObjectProvider<JavaMailSender> mailSenderProvider;
    private final com.vehiclehub.repository.BookingRepository bookingRepository;
    private final String from;
    private final String smtpHost;

    public NotificationService(
            ObjectProvider<JavaMailSender> mailSenderProvider,
            com.vehiclehub.repository.BookingRepository bookingRepository,
            @Value("${vehiclehub.notifications.from:no-reply@example.com}") String from,
            @Value("${spring.mail.host:}") String smtpHost
    ) {
        this.mailSenderProvider = mailSenderProvider;
        this.bookingRepository = bookingRepository;
        this.from = from;
        this.smtpHost = smtpHost;
    }

    public void sendRegistration(com.vehiclehub.model.User user) {
        send(user.getEmail(), "Welcome to VehicleHub", "Hello " + user.getFullName()
                + ",\n\nYour VehicleHub account was created successfully.\n\nRegards,\nVehicleHub");
    }

    public void sendPaymentResult(Booking booking, Payment payment) {
        boolean success = payment.getStatus().name().equals("SUCCESS");
        String subject = success ? "VehicleHub payment successful" : "VehicleHub payment failed";
        String body = "Hello " + booking.getCustomer().getFullName() + ",\n\n"
                + "Booking " + booking.getBookingReference() + " payment status: " + payment.getStatus() + ".\n"
                + (success ? "Your booking is confirmed.\nTransaction: " + payment.getTransactionId()
                : "Your booking remains pending payment. You may retry from your dashboard.")
                + "\n\nRegards,\nVehicleHub";
        send(booking.getCustomer().getEmail(), subject, body);
    }

    public void sendCancellation(Booking booking, BigDecimal refundAmount) {
        send(booking.getCustomer().getEmail(), "VehicleHub booking cancelled",
                "Hello " + booking.getCustomer().getFullName() + ",\n\nBooking "
                        + booking.getBookingReference() + " was cancelled.\nRefund amount: INR "
                        + refundAmount.toPlainString() + "\n\nRegards,\nVehicleHub");
    }

    @Scheduled(cron = "${vehiclehub.notifications.reminder-cron:0 0 9 * * *}")
    public void sendPickupReminders() {
        if (!isEnabled()) return;
        bookingRepository.findConfirmedBookingsForPickupOn(LocalDate.now().plusDays(1))
                .forEach(booking -> send(booking.getCustomer().getEmail(), "VehicleHub pickup reminder",
                        "Hello " + booking.getCustomer().getFullName() + ",\n\nYour booking "
                                + booking.getBookingReference() + " starts tomorrow at "
                                + booking.getPickupLocation().getName() + ".\n\nRegards,\nVehicleHub"));
    }

    private void send(String recipient, String subject, String body) {
        if (!isEnabled()) return;
        try {
            JavaMailSender sender = mailSenderProvider.getIfAvailable();
            if (sender == null) return;
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom(from);
            message.setTo(recipient);
            message.setSubject(subject);
            message.setText(body);
            sender.send(message);
        } catch (RuntimeException ex) {
            log.warn("VehicleHub notification could not be sent to {}: {}", recipient, ex.getMessage());
        }
    }

    private boolean isEnabled() {
        return smtpHost != null && !smtpHost.isBlank() && from != null && !from.isBlank();
    }
}
