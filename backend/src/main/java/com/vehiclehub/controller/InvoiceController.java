package com.vehiclehub.controller;

import com.vehiclehub.config.CustomUserDetails;
import com.vehiclehub.config.SecurityUtils;
import com.vehiclehub.dto.invoice.InvoiceResponse;
import com.vehiclehub.model.enums.Role;
import com.vehiclehub.service.InvoiceService;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/invoices")
public class InvoiceController {

    private final InvoiceService invoiceService;

    public InvoiceController(InvoiceService invoiceService) {
        this.invoiceService = invoiceService;
    }

    @GetMapping("/booking/{bookingId}")
    public ResponseEntity<InvoiceResponse> getInvoice(@PathVariable Long bookingId) {
        CustomUserDetails details = SecurityUtils.getCurrentUserDetails();
        boolean isAdmin = details.getRole() == Role.ADMIN;
        return ResponseEntity.ok(invoiceService.getInvoiceByBookingId(bookingId, details.getId(), isAdmin));
    }

    @GetMapping("/booking/{bookingId}/download")
    public ResponseEntity<String> downloadInvoice(@PathVariable Long bookingId) {
        CustomUserDetails details = SecurityUtils.getCurrentUserDetails();
        boolean isAdmin = details.getRole() == Role.ADMIN;
        InvoiceResponse invoice = invoiceService.getInvoiceByBookingId(bookingId, details.getId(), isAdmin);
        String html = invoiceService.renderPrintableHtml(invoice);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + invoice.invoiceNumber() + ".html\"")
                .contentType(MediaType.TEXT_HTML)
                .body(html);
    }
}
