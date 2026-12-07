package com.vehiclehub.service;

import com.vehiclehub.dto.invoice.InvoiceResponse;
import com.vehiclehub.exception.ForbiddenException;
import com.vehiclehub.exception.ResourceNotFoundException;
import com.vehiclehub.model.Booking;
import com.vehiclehub.model.Invoice;
import com.vehiclehub.model.Payment;
import com.vehiclehub.repository.InvoiceRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.UUID;

@Service
public class InvoiceService {

    private final InvoiceRepository invoiceRepository;

    public InvoiceService(InvoiceRepository invoiceRepository) {
        this.invoiceRepository = invoiceRepository;
    }

    @Transactional
    public Invoice createInvoiceForBooking(Booking booking, Payment payment) {
        return invoiceRepository.findDetailedByBookingId(booking.getId())
                .orElseGet(() -> {
                    Invoice inv = new Invoice();
                    inv.setInvoiceNumber("INV-" + LocalDate.now().getYear() + "-" + UUID.randomUUID().toString().substring(0, 6).toUpperCase());
                    inv.setBooking(booking);
                    inv.setPayment(payment);
                    inv.setSubtotal(booking.getBaseAmount());
                    inv.setDiscountAmount(booking.getDiscountAmount());
                    inv.setTaxAmount(booking.getTaxAmount());
                    inv.setDepositAmount(booking.getSecurityDepositSnapshot());
                    inv.setTotalAmount(payment.getTotalPaid());
                    inv.setBillingName(booking.getCustomer().getFullName());
                    inv.setBillingEmail(booking.getCustomer().getEmail());
                    inv.setBillingAddress(booking.getCustomer().getAddress());
                    return invoiceRepository.save(inv);
                });
    }

    @Transactional(readOnly = true)
    public InvoiceResponse getInvoiceByBookingId(Long bookingId, Long requesterId, boolean isAdmin) {
        Invoice inv = invoiceRepository.findDetailedByBookingId(bookingId)
                .orElseThrow(() -> new ResourceNotFoundException("Invoice not found for booking id: " + bookingId));
        if (!isAdmin && !inv.getBooking().getCustomer().getId().equals(requesterId)) {
            throw new ForbiddenException("You do not have permission to view this invoice.");
        }
        return InvoiceResponse.from(inv);
    }

    public String renderPrintableHtml(InvoiceResponse inv) {
        String issued = DateTimeFormatter.ofPattern("dd MMM yyyy, HH:mm z")
                .withZone(ZoneId.systemDefault())
                .format(inv.issuedAt());
        return """
            <!DOCTYPE html>
            <html lang="en">
            <head>
              <meta charset="UTF-8" />
              <title>VehicleHub Invoice %s</title>
              <style>
                body { font-family: 'Segoe UI', Arial, sans-serif; color: #0f172a; margin: 40px; background: #f8fafc; }
                .card { max-width: 780px; margin: 0 auto; background: #fff; border: 1px solid #cbd5e1; border-radius: 10px; padding: 36px; }
                .header { display: flex; justify-content: space-between; align-items: flex-start; border-bottom: 2px solid #0b1f3a; padding-bottom: 20px; margin-bottom: 24px; }
                .brand { font-size: 24px; font-weight: 700; color: #0b1f3a; }
                .sub { color: #64748b; font-size: 13px; }
                .grid { display: grid; grid-template-columns: 1fr 1fr; gap: 20px; margin-bottom: 24px; }
                .box { background: #f1f5f9; padding: 14px; border-radius: 8px; font-size: 14px; }
                table { width: 100%%; border-collapse: collapse; margin-top: 12px; }
                th, td { padding: 11px 10px; border-bottom: 1px solid #e2e8f0; text-align: left; font-size: 14px; }
                th { background: #0b1f3a; color: #fff; }
                .right { text-align: right; }
                .total-row td { font-weight: 700; font-size: 16px; border-top: 2px solid #0b1f3a; color: #0b1f3a; }
                .footer { margin-top: 28px; font-size: 12px; color: #64748b; text-align: center; }
              </style>
            </head>
            <body>
              <div class="card">
                <div class="header">
                  <div>
                    <div class="brand">VehicleHub</div>
                    <div class="sub">Premium Mobility &amp; Fleet Rental</div>
                  </div>
                  <div class="right">
                    <strong>TAX INVOICE</strong><br/>
                    <span>Invoice #: %s</span><br/>
                    <span>Booking Ref: %s</span><br/>
                    <span class="sub">Issued: %s</span>
                  </div>
                </div>
                <div class="grid">
                  <div class="box">
                    <strong>Billed To</strong><br/>
                    %s<br/>%s<br/>%s
                  </div>
                  <div class="box">
                    <strong>Vehicle &amp; Trip Details</strong><br/>
                    %s %s (%s)<br/>
                    Pickup: %s (%s)<br/>
                    Return: %s (%s)<br/>
                    Duration: %d day(s)
                  </div>
                </div>
                <table>
                  <thead>
                    <tr><th>Description</th><th class="right">Amount (INR)</th></tr>
                  </thead>
                  <tbody>
                    <tr><td>Base Rental (%d day(s) &times; %s/day)</td><td class="right">%s</td></tr>
                    <tr><td>Coupon Discount</td><td class="right">- %s</td></tr>
                    <tr><td>Taxes (18%% GST)</td><td class="right">%s</td></tr>
                    <tr><td>Refundable Security Deposit</td><td class="right">%s</td></tr>
                    <tr class="total-row"><td>Total Paid (%s &bull; %s)</td><td class="right">%s</td></tr>
                  </tbody>
                </table>
                <div class="footer">
                  Security deposit is refundable upon vehicle return inspection. Thank you for riding with VehicleHub!
                </div>
              </div>
            </body>
            </html>
            """.formatted(
                escape(inv.invoiceNumber()),
                escape(inv.invoiceNumber()),
                escape(inv.bookingReference()),
                escape(issued),
                escape(inv.billingName()),
                escape(inv.billingEmail()),
                escape(inv.billingAddress() != null ? inv.billingAddress() : "N/A"),
                escape(inv.vehicleBrand()),
                escape(inv.vehicleModel()),
                escape(inv.vehicleRegistrationNumber()),
                escape(inv.pickupLocation()),
                inv.pickupDate(),
                escape(inv.returnLocation()),
                inv.returnDate(),
                inv.totalDays(),
                inv.totalDays(),
                formatMoney(inv.dailyRate()),
                formatMoney(inv.subtotal()),
                formatMoney(inv.discountAmount()),
                formatMoney(inv.taxAmount()),
                formatMoney(inv.depositAmount()),
                escape(inv.paymentMethod().name()),
                escape(inv.transactionId()),
                formatMoney(inv.totalAmount())
        );
    }

    private String formatMoney(BigDecimal val) {
        return "INR " + (val != null ? val.toPlainString() : "0.00");
    }

    private String escape(String text) {
        if (text == null) return "";
        return text.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;");
    }
}
