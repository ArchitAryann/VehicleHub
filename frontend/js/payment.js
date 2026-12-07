let selectedMethod = 'UPI';
let bookingId = null;

document.addEventListener('DOMContentLoaded', async () => {
    await renderNavbar('dashboard');
    renderFooter();
    const user = await requireAuth();
    if (!user) return;

    const params = new URLSearchParams(window.location.search);
    bookingId = params.get('bookingId');
    if (!bookingId) {
        document.getElementById('booking-summary-box').innerHTML = '<div class="alert alert-danger">Missing bookingId.</div>';
        return;
    }

    document.querySelectorAll('#payment-method-tabs .nav-link').forEach(btn => {
        btn.addEventListener('click', () => {
            document.querySelectorAll('#payment-method-tabs .nav-link').forEach(b => b.classList.remove('active'));
            btn.classList.add('active');
            selectedMethod = btn.dataset.method;
            document.querySelectorAll('.payment-pane').forEach(p => p.classList.add('d-none'));
            document.getElementById(`pane-${selectedMethod}`).classList.remove('d-none');
        });
    });

    document.getElementById('pay-success-btn').addEventListener('click', () => processPayment('SUCCESS'));
    document.getElementById('pay-fail-btn').addEventListener('click', () => processPayment('FAILURE'));

    await loadBookingDetails();
});

async function loadBookingDetails() {
    const box = document.getElementById('booking-summary-box');
    try {
        const b = await apiFetch(`/api/bookings/${bookingId}`);
        if (b.status === 'CONFIRMED' || b.status === 'COMPLETED') {
            window.location.href = `/booking-confirmation.html?bookingId=${b.id}`;
            return;
        }
        if (b.status === 'CANCELLED') {
            box.innerHTML = '<div class="alert alert-warning">This booking has been cancelled and cannot be paid.</div>';
            document.getElementById('pay-success-btn').disabled = true;
            document.getElementById('pay-fail-btn').disabled = true;
            return;
        }

        box.innerHTML = `
          <div class="mb-3 pb-3 border-bottom">
            <div class="small text-primary fw-bold">${escapeHtml(b.bookingReference)}</div>
            <div class="fs-5 fw-bold">${escapeHtml(b.vehicleBrand)} ${escapeHtml(b.vehicleModel)}</div>
            <div class="small text-muted">${formatDate(b.pickupDate)} &rarr; ${formatDate(b.returnDate)} (${b.totalDays} day(s))</div>
            <div class="small text-muted">Pickup: ${escapeHtml(b.pickupLocationName)}, ${escapeHtml(b.pickupCity)}</div>
          </div>
          <div class="vstack gap-2 small">
            <div class="d-flex justify-content-between"><span>Base Rental</span><strong>${formatCurrency(b.baseAmount)}</strong></div>
            <div class="d-flex justify-content-between text-success"><span>Discount ${b.couponCode ? `(${escapeHtml(b.couponCode)})` : ''}</span><strong>- ${formatCurrency(b.discountAmount)}</strong></div>
            <div class="d-flex justify-content-between"><span>Taxes (18% GST)</span><strong>${formatCurrency(b.taxAmount)}</strong></div>
            <div class="d-flex justify-content-between"><span>Rental Subtotal</span><strong>${formatCurrency(b.finalAmount)}</strong></div>
            <div class="d-flex justify-content-between"><span>Refundable Security Deposit</span><strong>${formatCurrency(b.securityDepositSnapshot)}</strong></div>
            <hr class="my-2" />
            <div class="d-flex justify-content-between fs-5 fw-bold text-dark">
              <span>Total Amount</span><span>${formatCurrency(b.payableWithDeposit)}</span>
            </div>
          </div>
        `;
    } catch (err) {
        box.innerHTML = `<div class="alert alert-danger">${escapeHtml(err.message)}</div>`;
    }
}

async function processPayment(outcome) {
    const alertBox = document.getElementById('payment-status-alert');
    const okBtn = document.getElementById('pay-success-btn');
    const failBtn = document.getElementById('pay-fail-btn');

    alertBox.className = 'alert d-none';
    okBtn.disabled = true;
    failBtn.disabled = true;

    const payload = {
        bookingId: Number(bookingId),
        paymentMethod: selectedMethod,
        upiId: selectedMethod === 'UPI' ? document.getElementById('upi-id').value.trim() : null,
        cardLast4: selectedMethod === 'CARD' ? document.getElementById('card-last4').value.trim() : null,
        cardHolderName: selectedMethod === 'CARD' ? document.getElementById('card-holder').value.trim() : null,
        bankName: selectedMethod === 'NET_BANKING' ? document.getElementById('bank-name').value : null,
        simulateOutcome: outcome,
        failureReason: outcome === 'FAILURE' ? 'Simulated bank authorization decline' : null
    };

    try {
        const payment = await apiFetch('/api/payments/simulate', {
            method: 'POST',
            body: JSON.stringify(payload)
        });

        if (payment.status === 'SUCCESS') {
            window.location.href = `/booking-confirmation.html?bookingId=${bookingId}&txn=${encodeURIComponent(payment.transactionId)}`;
        } else {
            alertBox.className = 'alert alert-danger';
            alertBox.innerHTML = `
              <strong>Payment Failed (${escapeHtml(payment.transactionId)})</strong><br/>
              ${escapeHtml(payment.failureReason || 'Transaction declined.')} Your booking remains in <strong>PENDING_PAYMENT</strong> state — you may retry with any payment method.
            `;
            okBtn.disabled = false;
            failBtn.disabled = false;
        }
    } catch (err) {
        alertBox.className = 'alert alert-danger';
        alertBox.textContent = err.message;
        okBtn.disabled = false;
        failBtn.disabled = false;
    }
}
