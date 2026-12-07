let custBookings = [];
let cancelModal, reviewModal, inspectionsModal;

document.addEventListener('DOMContentLoaded', async () => {
    await renderNavbar('dashboard');
    renderFooter();
    const user = await requireAuth();
    if (!user) return;
    if (user.role === 'ADMIN') {
        window.location.href = '/admin-dashboard.html';
        return;
    }

    cancelModal = new bootstrap.Modal(document.getElementById('cancelModal'));
    reviewModal = new bootstrap.Modal(document.getElementById('reviewModal'));
    inspectionsModal = new bootstrap.Modal(document.getElementById('inspectionsModal'));

    document.querySelectorAll('#cust-tabs .nav-link').forEach(btn => {
        btn.addEventListener('click', () => {
            document.querySelectorAll('#cust-tabs .nav-link').forEach(b => b.classList.remove('active'));
            btn.classList.add('active');
            document.querySelectorAll('.cust-tab-pane').forEach(p => p.classList.add('d-none'));
            document.getElementById(`tab-${btn.dataset.tab}`).classList.remove('d-none');
        });
    });

    document.getElementById('booking-status-filter').addEventListener('change', renderBookingsTable);
    document.getElementById('confirm-cancel-btn').addEventListener('click', submitCancelBooking);
    document.getElementById('review-form').addEventListener('submit', submitReview);
    document.getElementById('profile-form').addEventListener('submit', saveProfile);
    document.getElementById('password-form').addEventListener('submit', updatePassword);

    await loadAllCustomerData();
});

async function loadAllCustomerData() {
    try {
        const [dash, bookings, payments, reviews] = await Promise.all([
            apiFetch('/api/customers/dashboard'),
            apiFetch('/api/bookings/my'),
            apiFetch('/api/payments/my'),
            apiFetch('/api/reviews/my')
        ]);

        document.getElementById('cust-welcome').textContent = `Welcome back, ${dash.profile.fullName}.`;
        renderKpis(dash);
        custBookings = bookings;
        renderBookingsTable();
        renderPaymentsTable(payments);
        renderReviewsList(reviews);
        hydrateProfile(dash.profile);
    } catch (err) {
        showToast(err.message, 'error');
    }
}

function renderKpis(dash) {
    document.getElementById('cust-kpis').innerHTML = `
      <div class="col-6 col-md-4 col-lg-2"><div class="vh-kpi-card"><div class="vh-kpi-label">Total</div><div class="vh-kpi-value">${dash.totalBookings}</div></div></div>
      <div class="col-6 col-md-4 col-lg-2"><div class="vh-kpi-card"><div class="vh-kpi-label">Active</div><div class="vh-kpi-value text-success">${dash.activeBookings}</div></div></div>
      <div class="col-6 col-md-4 col-lg-2"><div class="vh-kpi-card"><div class="vh-kpi-label">Pending Pay</div><div class="vh-kpi-value text-warning">${dash.pendingPaymentBookings}</div></div></div>
      <div class="col-6 col-md-4 col-lg-2"><div class="vh-kpi-card"><div class="vh-kpi-label">Completed</div><div class="vh-kpi-value text-primary">${dash.completedBookings}</div></div></div>
      <div class="col-6 col-md-4 col-lg-2"><div class="vh-kpi-card"><div class="vh-kpi-label">Cancelled</div><div class="vh-kpi-value text-danger">${dash.cancelledBookings}</div></div></div>
      <div class="col-6 col-md-4 col-lg-2"><div class="vh-kpi-card"><div class="vh-kpi-label">Net Spent</div><div class="vh-kpi-value fs-5 mt-2">${formatCurrency(dash.totalSpent)}</div></div></div>
    `;
}

function renderBookingsTable() {
    const filter = document.getElementById('booking-status-filter').value;
    const rows = filter === 'ALL' ? custBookings : custBookings.filter(b => b.status === filter);
    const tbody = document.getElementById('cust-bookings-body');

    if (!rows.length) {
        tbody.innerHTML = '<tr><td colspan="7" class="text-center py-4 text-muted">No bookings found.</td></tr>';
        return;
    }

    tbody.innerHTML = rows.map(b => `
      <tr>
        <td>
          <div class="fw-bold">${escapeHtml(b.bookingReference)}</div>
          <div class="small text-muted">${formatDate(b.createdAt)}</div>
        </td>
        <td>
          <div class="fw-semibold">${escapeHtml(b.vehicleBrand)} ${escapeHtml(b.vehicleModel)}</div>
          <div class="small text-muted">${escapeHtml(b.vehicleRegistrationNumber)}</div>
        </td>
        <td>
          <div>${formatDate(b.pickupDate)} &rarr; ${formatDate(b.returnDate)}</div>
          <div class="small text-muted">${b.totalDays} day(s)</div>
        </td>
        <td class="small">
          <div>From: ${escapeHtml(b.pickupCity)}</div>
          <div>To: ${escapeHtml(b.returnCity)}</div>
        </td>
        <td>
          <div class="fw-bold">${formatCurrency(b.finalAmount)}</div>
          <div class="small text-muted">Dep: ${formatCurrency(b.securityDepositSnapshot)}</div>
        </td>
        <td>
          <span class="${badgeClass(b.status)}">${escapeHtml(b.status)}</span>
          ${b.status === 'CANCELLED' && Number(b.refundAmount) > 0 ? `<div class="small text-success mt-1">Refunded: ${formatCurrency(b.refundAmount)}</div>` : ''}
        </td>
        <td class="text-end">
          <div class="d-flex justify-content-end flex-wrap gap-1">
            ${b.status === 'PENDING_PAYMENT' ? `<a href="/payment.html?bookingId=${b.id}" class="btn btn-sm btn-success">Pay Now</a>` : ''}
            ${b.hasInvoice ? `<a href="${API_BASE}/api/invoices/booking/${b.id}/download" class="btn btn-sm btn-outline-primary">Invoice</a>` : ''}
            ${(b.status === 'CONFIRMED' || b.status === 'COMPLETED') ? `<button class="btn btn-sm btn-outline-secondary" onclick="viewInspections(${b.id})">Inspect</button>` : ''}
            ${(b.status === 'CONFIRMED' || b.status === 'COMPLETED') && !b.hasReview ? `<button class="btn btn-sm btn-outline-warning text-dark" onclick="openReviewModal(${b.id})">Review</button>` : ''}
            ${b.cancellable ? `<button class="btn btn-sm btn-outline-danger" onclick="openCancelModal(${b.id})">Cancel</button>` : ''}
          </div>
        </td>
      </tr>
    `).join('');
}

function renderPaymentsTable(payments) {
    const tbody = document.getElementById('cust-payments-body');
    if (!payments.length) {
        tbody.innerHTML = '<tr><td colspan="8" class="text-center py-4 text-muted">No payment records yet.</td></tr>';
        return;
    }
    tbody.innerHTML = payments.map(p => `
      <tr>
        <td><div class="fw-bold">${escapeHtml(p.transactionId)}</div><div class="small text-muted">${formatDate(p.createdAt)}</div></td>
        <td><div class="fw-semibold">${escapeHtml(p.bookingReference)}</div><div class="small text-muted">${escapeHtml(p.vehicleName)}</div></td>
        <td><div>${escapeHtml(p.paymentMethod)}</div><div class="small text-muted">${escapeHtml(p.paymentReferenceMasked)}</div></td>
        <td>${formatCurrency(p.rentalAmount)}</td>
        <td>${formatCurrency(p.depositAmount)}</td>
        <td><span class="${badgeClass(p.status)}">${escapeHtml(p.status)}</span></td>
        <td><span class="${badgeClass(p.depositStatus)}">${escapeHtml(p.depositStatus)}</span></td>
        <td>${Number(p.refundAmount) > 0 ? `${formatCurrency(p.refundAmount)} (${escapeHtml(p.refundStatus)})` : '-'}</td>
      </tr>
    `).join('');
}

function renderReviewsList(reviews) {
    const root = document.getElementById('cust-reviews-list');
    if (!reviews.length) {
        root.innerHTML = '<p class="text-muted small mb-0">You have not submitted any reviews yet.</p>';
        return;
    }
    root.innerHTML = reviews.map(r => `
      <div class="border rounded-3 p-3 mb-3">
        <div class="d-flex justify-content-between align-items-center">
          <div>
            <strong>${escapeHtml(r.vehicleName)}</strong>
            <span class="text-muted small ms-2">(${escapeHtml(r.bookingReference)})</span>
          </div>
          <span class="text-warning">${'★'.repeat(r.rating)}${'☆'.repeat(5 - r.rating)}</span>
        </div>
        <div class="fw-semibold mt-2">${escapeHtml(r.title)}</div>
        <p class="small text-secondary mb-1">${escapeHtml(r.comment)}</p>
        <div class="small text-muted">Submitted on ${formatDate(r.createdAt)}</div>
      </div>
    `).join('');
}

function hydrateProfile(prof) {
    document.getElementById('prof-name').value = prof.fullName || '';
    document.getElementById('prof-email').value = prof.email || '';
    document.getElementById('prof-phone').value = prof.phone || '';
    document.getElementById('prof-license').value = prof.driverLicenseNumber || '';
    document.getElementById('prof-address').value = prof.address || '';
}

function openCancelModal(id) {
    document.getElementById('cancel-booking-id').value = id;
    document.getElementById('cancel-reason').value = '';
    cancelModal.show();
}

async function submitCancelBooking() {
    const id = document.getElementById('cancel-booking-id').value;
    const reason = document.getElementById('cancel-reason').value;
    try {
        await apiFetch(`/api/bookings/${id}/cancel`, {
            method: 'POST',
            body: JSON.stringify({ reason })
        });
        cancelModal.hide();
        showToast('Booking cancelled successfully.', 'success');
        await loadAllCustomerData();
    } catch (err) {
        showToast(err.message, 'error');
    }
}

function openReviewModal(id) {
    document.getElementById('review-booking-id').value = id;
    document.getElementById('review-form').reset();
    document.getElementById('review-booking-id').value = id;
    reviewModal.show();
}

async function submitReview(e) {
    e.preventDefault();
    try {
        await apiFetch('/api/reviews', {
            method: 'POST',
            body: JSON.stringify({
                bookingId: Number(document.getElementById('review-booking-id').value),
                rating: Number(document.getElementById('review-rating').value),
                title: document.getElementById('review-title').value,
                comment: document.getElementById('review-comment').value
            })
        });
        reviewModal.hide();
        showToast('Thank you! Review submitted.', 'success');
        await loadAllCustomerData();
    } catch (err) {
        showToast(err.message, 'error');
    }
}

async function viewInspections(bookingId) {
    const body = document.getElementById('inspections-modal-body');
    body.innerHTML = 'Loading inspections...';
    inspectionsModal.show();
    try {
        const list = await apiFetch(`/api/inspections/booking/${bookingId}`);
        if (!list.length) {
            body.innerHTML = '<p class="text-muted mb-0">No pickup or return inspections recorded for this booking yet.</p>';
            return;
        }
        body.innerHTML = list.map(i => `
          <div class="border rounded-3 p-3 mb-3">
            <div class="d-flex justify-content-between mb-2">
              <span class="badge bg-primary">${escapeHtml(i.inspectionType)} INSPECTION</span>
              <span class="small text-muted">${formatDate(i.inspectedAt)} &bull; Inspector: ${escapeHtml(i.inspectorName)}</span>
            </div>
            <div class="row g-2 small">
              <div class="col-md-4"><strong>Fuel:</strong> ${escapeHtml(i.fuelLevel)}</div>
              <div class="col-md-4"><strong>Odometer:</strong> ${i.odometerReading} km</div>
              <div class="col-md-4"><strong>Extra Charges:</strong> ${formatCurrency(i.extraCharges)}</div>
              <div class="col-md-6"><strong>Exterior:</strong> ${escapeHtml(i.exteriorCondition)}</div>
              <div class="col-md-6"><strong>Interior:</strong> ${escapeHtml(i.interiorCondition)}</div>
              <div class="col-12"><strong>Damage Notes:</strong> ${escapeHtml(i.damageNotes || 'None')}</div>
            </div>
          </div>
        `).join('');
    } catch (err) {
        body.innerHTML = `<div class="alert alert-danger mb-0">${escapeHtml(err.message)}</div>`;
    }
}

async function saveProfile(e) {
    e.preventDefault();
    try {
        await apiFetch('/api/customers/profile', {
            method: 'PUT',
            body: JSON.stringify({
                fullName: document.getElementById('prof-name').value,
                phone: document.getElementById('prof-phone').value,
                driverLicenseNumber: document.getElementById('prof-license').value,
                address: document.getElementById('prof-address').value
            })
        });
        showToast('Profile updated successfully.', 'success');
        await renderNavbar('dashboard');
    } catch (err) {
        showToast(err.message, 'error');
    }
}

async function updatePassword(e) {
    e.preventDefault();
    try {
        await apiFetch('/api/customers/change-password', {
            method: 'POST',
            body: JSON.stringify({
                currentPassword: document.getElementById('curr-pass').value,
                newPassword: document.getElementById('new-pass').value
            })
        });
        document.getElementById('password-form').reset();
        showToast('Password updated successfully.', 'success');
    } catch (err) {
        showToast(err.message, 'error');
    }
}
