let adminVehicles = [];
let adminLocations = [];
let adminCoupons = [];
let chartInstances = {};
let vehicleModal, maintenanceModal, couponModal, inspectModal, locationModal;

document.addEventListener('DOMContentLoaded', async () => {
    await renderNavbar('dashboard');
    const user = await requireAuth('ADMIN');
    if (!user) return;

    vehicleModal = new bootstrap.Modal(document.getElementById('vehicleModal'));
    maintenanceModal = new bootstrap.Modal(document.getElementById('maintenanceModal'));
    couponModal = new bootstrap.Modal(document.getElementById('couponModal'));
    inspectModal = new bootstrap.Modal(document.getElementById('adminInspectModal'));
    locationModal = new bootstrap.Modal(document.getElementById('locationModal'));

    document.querySelectorAll('.vh-admin-nav-btn').forEach(btn => {
        btn.addEventListener('click', () => switchAdminSection(btn.dataset.section));
    });

    document.getElementById('vehicle-form').addEventListener('submit', saveVehicle);
    document.getElementById('maintenance-form').addEventListener('submit', saveMaintenance);
    document.getElementById('coupon-form').addEventListener('submit', saveCoupon);
    document.getElementById('inspection-form').addEventListener('submit', saveInspection);
    document.getElementById('location-form').addEventListener('submit', saveLocation);

    const today = new Date();
    const threeMonthsAgo = new Date(today);
    threeMonthsAgo.setMonth(threeMonthsAgo.getMonth() - 3);
    const threeMonthsAhead = new Date(today);
    threeMonthsAhead.setMonth(threeMonthsAhead.getMonth() + 3);
    document.getElementById('report-from').value = threeMonthsAgo.toISOString().split('T')[0];
    document.getElementById('report-to').value = threeMonthsAhead.toISOString().split('T')[0];

    await loadDashboardOverview();
});

async function switchAdminSection(section) {
    document.querySelectorAll('.vh-admin-nav-btn').forEach(b => b.classList.toggle('active', b.dataset.section === section));
    document.querySelectorAll('.admin-section').forEach(s => s.classList.add('d-none'));
    document.getElementById(`sec-${section}`).classList.remove('d-none');

    switch (section) {
        case 'overview': await loadDashboardOverview(); break;
        case 'vehicles': await loadAdminVehicles(); break;
        case 'hubs': await loadAdminHubs(); break;
        case 'bookings': await loadAdminBookings(); break;
        case 'customers': await loadAdminCustomers(); break;
        case 'payments': await loadAdminPayments(); break;
        case 'maintenance': await loadAdminMaintenance(); break;
        case 'coupons': await loadAdminCoupons(); break;
        case 'reviews': await loadAdminReviews(); break;
        case 'reports': await loadRevenueReport(); break;
    }
}

async function loadDashboardOverview() {
    try {
        const d = await apiFetch('/api/admin/dashboard');
        document.getElementById('admin-kpis').innerHTML = `
          <div class="col-6 col-md-4 col-xl-3"><div class="vh-kpi-card"><div class="vh-kpi-label">Customers</div><div class="vh-kpi-value">${d.totalCustomers}</div></div></div>
          <div class="col-6 col-md-4 col-xl-3"><div class="vh-kpi-card"><div class="vh-kpi-label">Total Vehicles</div><div class="vh-kpi-value">${d.totalVehicles}</div></div></div>
          <div class="col-6 col-md-4 col-xl-3"><div class="vh-kpi-card"><div class="vh-kpi-label">Under Maintenance</div><div class="vh-kpi-value text-primary">${d.maintenanceVehicles}</div></div></div>
          <div class="col-6 col-md-4 col-xl-3"><div class="vh-kpi-card"><div class="vh-kpi-label">Total Bookings</div><div class="vh-kpi-value">${d.totalBookings}</div></div></div>
          <div class="col-6 col-md-4 col-xl-3"><div class="vh-kpi-card"><div class="vh-kpi-label">Active Bookings</div><div class="vh-kpi-value text-success">${d.activeBookings}</div></div></div>
          <div class="col-6 col-md-4 col-xl-3"><div class="vh-kpi-card"><div class="vh-kpi-label">Pending Payments</div><div class="vh-kpi-value">${d.pendingPaymentBookings}</div></div></div>
          <div class="col-6 col-md-4 col-xl-3"><div class="vh-kpi-card"><div class="vh-kpi-label">Completed Bookings</div><div class="vh-kpi-value">${d.completedBookings}</div></div></div>
          <div class="col-6 col-md-4 col-xl-3"><div class="vh-kpi-card"><div class="vh-kpi-label">Rental Revenue</div><div class="vh-kpi-value fs-5 mt-2 text-success">${formatCurrency(d.totalRentalRevenue)}</div></div></div>
        `;
        renderCharts(d);
    } catch (err) {
        showToast(err.message, 'error');
    }
}

function renderCharts(d) {
    Object.values(chartInstances).forEach(c => c.destroy());
    chartInstances = {};

    chartInstances.rev = new Chart(document.getElementById('chart-monthly-revenue'), {
        type: 'bar',
        data: {
            labels: d.monthlyRevenue.map(x => x.month),
            datasets: [{
                label: 'Revenue (INR)',
                data: d.monthlyRevenue.map(x => x.revenue),
                backgroundColor: '#2563EB',
                borderRadius: 6
            }]
        },
        options: { responsive: true, plugins: { legend: { display: false } } }
    });

    chartInstances.trends = new Chart(document.getElementById('chart-booking-trends'), {
        type: 'line',
        data: {
            labels: d.bookingTrends.map(x => x.month),
            datasets: [
                { label: 'Confirmed/Completed', data: d.bookingTrends.map(x => x.confirmedOrCompleted), borderColor: '#059669', tension: 0.3 },
                { label: 'Cancelled', data: d.bookingTrends.map(x => x.cancelled), borderColor: '#DC2626', tension: 0.3 }
            ]
        },
        options: { responsive: true }
    });

    chartInstances.topVeh = new Chart(document.getElementById('chart-top-vehicles'), {
        type: 'bar',
        data: {
            labels: d.mostRentedVehicles.length ? d.mostRentedVehicles.map(x => x.vehicleName) : ['No Rentals'],
            datasets: [{
                label: 'Bookings',
                data: d.mostRentedVehicles.length ? d.mostRentedVehicles.map(x => x.rentalCount) : [0],
                backgroundColor: '#0B1F3A',
                borderRadius: 6
            }]
        },
        options: { indexAxis: 'y', responsive: true, plugins: { legend: { display: false } } }
    });

    chartInstances.cat = new Chart(document.getElementById('chart-categories'), {
        type: 'doughnut',
        data: {
            labels: Object.keys(d.categoryDistribution),
            datasets: [{
                data: Object.values(d.categoryDistribution),
                backgroundColor: ['#2563EB', '#0B1F3A', '#38BDF8']
            }]
        },
        options: { responsive: true }
    });
}

async function loadAdminVehicles() {
    const [vehicles, locations] = await Promise.all([
        apiFetch('/api/admin/vehicles'),
        apiFetch('/api/admin/locations')
    ]);
    adminVehicles = vehicles;
    adminLocations = locations;

    document.getElementById('veh-location').innerHTML = locations.map(l =>
        `<option value="${l.id}">${escapeHtml(l.city)} — ${escapeHtml(l.name)}</option>`
    ).join('');

    const tbody = document.getElementById('admin-vehicles-body');
    tbody.innerHTML = vehicles.map(v => `
      <tr>
        <td><div class="fw-bold">${escapeHtml(v.brand)} ${escapeHtml(v.model)}</div><div class="small text-muted">${escapeHtml(v.fuelType)} &bull; ${escapeHtml(v.transmission)}</div></td>
        <td><code>${escapeHtml(v.registrationNumber)}</code></td>
        <td>${escapeHtml(v.category)}</td>
        <td class="small">${escapeHtml(v.locationCity)}</td>
        <td><strong>${formatCurrency(v.pricePerDay)}</strong><div class="small text-muted">Dep: ${formatCurrency(v.securityDeposit)}</div></td>
        <td><span class="${badgeClass(v.status)}">${escapeHtml(v.status)}</span></td>
        <td class="text-end">
          <button class="btn btn-sm btn-outline-primary me-1" onclick="openVehicleModal(${v.id})">Edit</button>
          ${v.status !== 'INACTIVE'
            ? `<button class="btn btn-sm btn-outline-danger" onclick="deactivateVehicle(${v.id})">Deactivate</button>`
            : `<button class="btn btn-sm btn-outline-success" onclick="activateVehicle(${v.id})">Activate</button>`}
        </td>
      </tr>
    `).join('');
}

function openVehicleModal(id = null) {
    document.getElementById('vehicle-form').reset();
    document.getElementById('veh-id').value = id || '';
    document.getElementById('vehicle-modal-title').textContent = id ? 'Edit Vehicle' : 'Add Vehicle';

    if (id) {
        const v = adminVehicles.find(x => x.id === id);
        if (v) {
            document.getElementById('veh-brand').value = v.brand;
            document.getElementById('veh-model').value = v.model;
            document.getElementById('veh-reg').value = v.registrationNumber;
            document.getElementById('veh-category').value = v.category;
            document.getElementById('veh-fuel').value = v.fuelType;
            document.getElementById('veh-trans').value = v.transmission;
            document.getElementById('veh-seats').value = v.seatingCapacity;
            document.getElementById('veh-mileage').value = v.mileage;
            document.getElementById('veh-price').value = v.pricePerDay;
            document.getElementById('veh-deposit').value = v.securityDeposit;
            document.getElementById('veh-location').value = v.locationId;
            document.getElementById('veh-image').value = v.primaryImageUrl || '';
            document.getElementById('veh-desc').value = v.description || '';
        }
    }
    vehicleModal.show();
}

async function saveVehicle(e) {
    e.preventDefault();
    const id = document.getElementById('veh-id').value;
    const payload = {
        brand: document.getElementById('veh-brand').value,
        model: document.getElementById('veh-model').value,
        registrationNumber: document.getElementById('veh-reg').value,
        category: document.getElementById('veh-category').value,
        fuelType: document.getElementById('veh-fuel').value,
        transmission: document.getElementById('veh-trans').value,
        seatingCapacity: Number(document.getElementById('veh-seats').value),
        mileage: document.getElementById('veh-mileage').value,
        pricePerDay: Number(document.getElementById('veh-price').value),
        securityDeposit: Number(document.getElementById('veh-deposit').value),
        locationId: Number(document.getElementById('veh-location').value),
        primaryImageUrl: document.getElementById('veh-image').value,
        description: document.getElementById('veh-desc').value
    };
    try {
        if (id) {
            await apiFetch(`/api/admin/vehicles/${id}`, { method: 'PUT', body: JSON.stringify(payload) });
        } else {
            await apiFetch('/api/admin/vehicles', { method: 'POST', body: JSON.stringify(payload) });
        }
        vehicleModal.hide();
        showToast('Vehicle saved.', 'success');
        await loadAdminVehicles();
    } catch (err) {
        showToast(err.message, 'error');
    }
}

function emptyTableRow(columns, message) {
    return `<tr><td colspan="${columns}" class="text-center text-muted py-4">${escapeHtml(message)}</td></tr>`;
}

async function deactivateVehicle(id) {
    if (!confirm('Deactivate this vehicle? It will be hidden from new bookings.')) return;
    try {
        await apiFetch(`/api/admin/vehicles/${id}`, { method: 'DELETE' });
        showToast('Vehicle deactivated.', 'success');
        await loadAdminVehicles();
    } catch (err) {
        showToast(err.message, 'error');
    }
}

async function activateVehicle(id) {
    try {
        await apiFetch(`/api/admin/vehicles/${id}/status`, { method: 'PATCH', body: JSON.stringify({ status: 'AVAILABLE' }) });
        showToast('Vehicle activated.', 'success');
        await loadAdminVehicles();
    } catch (err) {
        showToast(err.message, 'error');
    }
}

async function loadAdminBookings() {
    const bookings = await apiFetch('/api/admin/bookings');
    document.getElementById('admin-bookings-body').innerHTML = bookings.map(b => `
      <tr>
        <td><strong>${escapeHtml(b.bookingReference)}</strong></td>
        <td><div>${escapeHtml(b.customerName)}</div><div class="small text-muted">${escapeHtml(b.customerEmail)}</div></td>
        <td>${escapeHtml(b.vehicleBrand)} ${escapeHtml(b.vehicleModel)}</td>
        <td class="small">${formatDate(b.pickupDate)} &rarr; ${formatDate(b.returnDate)}</td>
        <td>${formatCurrency(b.finalAmount)}</td>
        <td><span class="${badgeClass(b.status)}">${escapeHtml(b.status)}</span></td>
        <td class="text-end">
          ${(b.status === 'CONFIRMED' || b.status === 'COMPLETED') ? `<button class="btn btn-sm btn-outline-secondary me-1" onclick="openInspectModal(${b.id})">Inspect</button>` : ''}
          ${b.status === 'CONFIRMED' ? `<button class="btn btn-sm btn-success me-1" onclick="completeBooking(${b.id})">Complete</button>` : ''}
          ${(b.status === 'PENDING_PAYMENT' || b.status === 'CONFIRMED') ? `<button class="btn btn-sm btn-outline-danger" onclick="adminCancelBooking(${b.id})">Cancel</button>` : ''}
        </td>
      </tr>
    `).join('') || emptyTableRow(7, 'No bookings yet.');
}

async function completeBooking(id) {
    try {
        await apiFetch(`/api/admin/bookings/${id}/complete`, { method: 'POST' });
        showToast('Booking marked completed & deposit released.', 'success');
        await loadAdminBookings();
    } catch (err) { showToast(err.message, 'error'); }
}

async function adminCancelBooking(id) {
    if (!confirm('Cancel this booking and process the refund rules?')) return;
    try {
        await apiFetch(`/api/admin/bookings/${id}/cancel`, { method: 'POST', body: JSON.stringify({ reason: 'Cancelled by admin' }) });
        showToast('Booking cancelled.', 'success');
        await loadAdminBookings();
    } catch (err) { showToast(err.message, 'error'); }
}

function openInspectModal(bookingId) {
    document.getElementById('insp-booking-id').value = bookingId;
    inspectModal.show();
}

async function saveInspection(e) {
    e.preventDefault();
    try {
        await apiFetch('/api/inspections', {
            method: 'POST',
            body: JSON.stringify({
                bookingId: Number(document.getElementById('insp-booking-id').value),
                inspectionType: document.getElementById('insp-type').value,
                fuelLevel: document.getElementById('insp-fuel').value,
                odometerReading: Number(document.getElementById('insp-odo').value),
                extraCharges: Number(document.getElementById('insp-extra').value || 0),
                exteriorCondition: document.getElementById('insp-ext').value,
                interiorCondition: document.getElementById('insp-int').value,
                damageNotes: document.getElementById('insp-notes').value
            })
        });
        inspectModal.hide();
        showToast('Inspection recorded.', 'success');
    } catch (err) { showToast(err.message, 'error'); }
}

async function loadAdminCustomers() {
    const customers = await apiFetch('/api/admin/customers');
    document.getElementById('admin-customers-body').innerHTML = customers.map(c => `
      <tr>
        <td class="fw-semibold">${escapeHtml(c.fullName)}</td>
        <td>${escapeHtml(c.email)}</td>
        <td>${escapeHtml(c.phone)}</td>
        <td>${escapeHtml(c.driverLicenseNumber || '-')}</td>
        <td><span class="${badgeClass(c.active ? 'available' : 'inactive')}">${c.active ? 'ACTIVE' : 'DISABLED'}</span></td>
        <td class="text-end">
          <button class="btn btn-sm ${c.active ? 'btn-outline-danger' : 'btn-outline-success'}" onclick="toggleCustomer(${c.id}, ${!c.active})">
            ${c.active ? 'Deactivate' : 'Activate'}
          </button>
        </td>
      </tr>
    `).join('');
}

async function toggleCustomer(id, active) {
    const verb = active ? 'activate' : 'deactivate';
    if (!confirm(`Do you want to ${verb} this customer?`)) return;
    try {
        await apiFetch(`/api/admin/customers/${id}/status`, { method: 'PATCH', body: JSON.stringify({ active }) });
        showToast('Customer status updated.', 'success');
        await loadAdminCustomers();
    } catch (err) { showToast(err.message, 'error'); }
}

async function loadAdminPayments() {
    const payments = await apiFetch('/api/admin/payments');
    document.getElementById('admin-payments-body').innerHTML = payments.map(p => `
      <tr>
        <td><strong>${escapeHtml(p.transactionId)}</strong><div class="small text-muted">${formatDate(p.createdAt)}</div></td>
        <td><div>${escapeHtml(p.bookingReference)}</div><div class="small text-muted">${escapeHtml(p.customerName)}</div></td>
        <td><div>${escapeHtml(p.paymentMethod)}</div><div class="small text-muted">${escapeHtml(p.paymentReferenceMasked)}</div></td>
        <td>${formatCurrency(p.rentalAmount)}</td>
        <td>${formatCurrency(p.depositAmount)}</td>
        <td><span class="${badgeClass(p.status)}">${escapeHtml(p.status)}</span></td>
        <td><span class="${badgeClass(p.depositStatus)}">${escapeHtml(p.depositStatus)}</span></td>
        <td class="text-end">
          ${p.depositStatus === 'HELD' ? `
            <button class="btn btn-sm btn-outline-success me-1" onclick="updateDeposit(${p.id}, 'RELEASED')">Release</button>
            <button class="btn btn-sm btn-outline-danger" onclick="updateDeposit(${p.id}, 'FORFEITED')">Forfeit</button>
          ` : '-'}
        </td>
      </tr>
    `).join('');
}

async function updateDeposit(paymentId, depositStatus) {
    const label = depositStatus === 'FORFEITED' ? 'forfeit this security deposit' : 'release this security deposit';
    if (!confirm(`Do you want to ${label}? Rental revenue is not changed.`)) return;
    try {
        await apiFetch(`/api/admin/payments/${paymentId}/deposit`, { method: 'PATCH', body: JSON.stringify({ depositStatus }) });
        showToast(`Deposit marked ${depositStatus}.`, 'success');
        await loadAdminPayments();
    } catch (err) { showToast(err.message, 'error'); }
}

async function loadAdminMaintenance() {
    const [records, vehicles] = await Promise.all([
        apiFetch('/api/admin/maintenance'),
        apiFetch('/api/admin/vehicles')
    ]);
    adminVehicles = vehicles;
    document.getElementById('maint-vehicle').innerHTML = vehicles.map(v =>
        `<option value="${v.id}">${escapeHtml(v.brand)} ${escapeHtml(v.model)} (${escapeHtml(v.registrationNumber)})</option>`
    ).join('');

    document.getElementById('admin-maintenance-body').innerHTML = records.map(m => `
      <tr>
        <td><strong>${escapeHtml(m.vehicleName)}</strong><div class="small text-muted">${escapeHtml(m.registrationNumber)}</div></td>
        <td><div>${escapeHtml(m.maintenanceType)}</div><div class="small text-muted">${escapeHtml(m.description)}</div></td>
        <td>${escapeHtml(m.serviceCenter)}</td>
        <td class="small">${formatDate(m.startDate)} &rarr; ${formatDate(m.endDate)}</td>
        <td>${formatCurrency(m.cost)}</td>
        <td><span class="${badgeClass(m.status)}">${escapeHtml(m.status)}</span></td>
        <td class="text-end">
          ${m.status === 'SCHEDULED' ? `<button class="btn btn-sm btn-outline-primary me-1" onclick="setMaintenanceStatus(${m.id}, 'IN_PROGRESS')">Start</button>` : ''}
          ${m.status !== 'COMPLETED' ? `<button class="btn btn-sm btn-success" onclick="setMaintenanceStatus(${m.id}, 'COMPLETED')">Complete</button>` : '-'}
        </td>
      </tr>
    `).join('');
}

function openMaintenanceModal() {
    document.getElementById('maintenance-form').reset();
    document.getElementById('maint-start').value = todayIso();
    document.getElementById('maint-end').value = todayIso();
    maintenanceModal.show();
}

async function saveMaintenance(e) {
    e.preventDefault();
    try {
        await apiFetch('/api/admin/maintenance', {
            method: 'POST',
            body: JSON.stringify({
                vehicleId: Number(document.getElementById('maint-vehicle').value),
                maintenanceType: document.getElementById('maint-type').value,
                serviceCenter: document.getElementById('maint-center').value,
                startDate: document.getElementById('maint-start').value,
                endDate: document.getElementById('maint-end').value,
                cost: Number(document.getElementById('maint-cost').value),
                status: document.getElementById('maint-status').value,
                description: document.getElementById('maint-desc').value
            })
        });
        maintenanceModal.hide();
        showToast('Maintenance record saved.', 'success');
        await loadAdminMaintenance();
    } catch (err) { showToast(err.message, 'error'); }
}

async function setMaintenanceStatus(id, status) {
    try {
        await apiFetch(`/api/admin/maintenance/${id}/status`, { method: 'PATCH', body: JSON.stringify({ status }) });
        showToast(`Maintenance updated to ${status}.`, 'success');
        await loadAdminMaintenance();
    } catch (err) { showToast(err.message, 'error'); }
}

async function loadAdminCoupons() {
    const coupons = await apiFetch('/api/admin/coupons');
    adminCoupons = coupons;
    document.getElementById('admin-coupons-body').innerHTML = coupons.map(c => `
      <tr>
        <td><strong class="text-primary">${escapeHtml(c.code)}</strong></td>
        <td class="small">${escapeHtml(c.description)}</td>
        <td>${c.discountType === 'PERCENTAGE' ? `${c.discountValue}% (max ${formatCurrency(c.maxDiscountAmount || 0)})` : formatCurrency(c.discountValue)}</td>
        <td class="small">${formatDate(c.validFrom)} &rarr; ${formatDate(c.validUntil)}</td>
        <td>${c.usedCount} / ${c.usageLimit}</td>
        <td><span class="${badgeClass(c.active ? 'available' : 'inactive')}">${c.active ? 'ACTIVE' : 'INACTIVE'}</span></td>
        <td class="text-end">
          <button class="btn btn-sm ${c.active ? 'btn-outline-danger' : 'btn-outline-success'}" onclick="toggleCoupon(${c.id}, ${!c.active})">
            ${c.active ? 'Disable' : 'Enable'}
          </button>
        </td>
      </tr>
    `).join('');
}

function openCouponModal() {
    document.getElementById('coupon-form').reset();
    document.getElementById('coup-from').value = todayIso();
    const nextYr = new Date();
    nextYr.setFullYear(nextYr.getFullYear() + 1);
    document.getElementById('coup-until').value = nextYr.toISOString().split('T')[0];
    couponModal.show();
}

async function saveCoupon(e) {
    e.preventDefault();
    try {
        await apiFetch('/api/admin/coupons', {
            method: 'POST',
            body: JSON.stringify({
                code: document.getElementById('coup-code').value.trim().toUpperCase(),
                discountType: document.getElementById('coup-type').value,
                description: document.getElementById('coup-desc').value,
                discountValue: Number(document.getElementById('coup-val').value),
                minBookingAmount: Number(document.getElementById('coup-min').value || 0),
                maxDiscountAmount: Number(document.getElementById('coup-max').value || 0),
                validFrom: document.getElementById('coup-from').value,
                validUntil: document.getElementById('coup-until').value,
                usageLimit: Number(document.getElementById('coup-limit').value || 100),
                active: true
            })
        });
        couponModal.hide();
        showToast('Coupon created.', 'success');
        await loadAdminCoupons();
    } catch (err) { showToast(err.message, 'error'); }
}

async function toggleCoupon(id, active) {
    try {
        await apiFetch(`/api/admin/coupons/${id}/toggle`, { method: 'PATCH', body: JSON.stringify({ active }) });
        showToast('Coupon status updated.', 'success');
        await loadAdminCoupons();
    } catch (err) { showToast(err.message, 'error'); }
}

async function loadAdminReviews() {
    const reviews = await apiFetch('/api/admin/reviews');
    document.getElementById('admin-reviews-body').innerHTML = reviews.map(r => `
      <tr>
        <td class="fw-semibold">${escapeHtml(r.vehicleName)}</td>
        <td>${escapeHtml(r.customerName)}<div class="small text-muted">${escapeHtml(r.bookingReference)}</div></td>
        <td class="text-warning">${'★'.repeat(r.rating)}${'☆'.repeat(5 - r.rating)}</td>
        <td><div class="fw-semibold">${escapeHtml(r.title)}</div><div class="small text-muted">${escapeHtml(r.comment)}</div></td>
        <td class="text-end"><button class="btn btn-sm btn-outline-danger" onclick="deleteReview(${r.id})">Delete</button></td>
      </tr>
    `).join('') || '<tr><td colspan="5" class="text-center py-4 text-muted">No reviews submitted yet.</td></tr>';
}

async function deleteReview(id) {
    try {
        await apiFetch(`/api/admin/reviews/${id}`, { method: 'DELETE' });
        showToast('Review deleted.', 'success');
        await loadAdminReviews();
    } catch (err) { showToast(err.message, 'error'); }
}

async function loadRevenueReport() {
    const from = document.getElementById('report-from').value;
    const to = document.getElementById('report-to').value;
    try {
        const rep = await apiFetch(`/api/admin/reports/revenue?from=${from}&to=${to}`);
        document.getElementById('report-kpis').innerHTML = `
          <div class="col-6 col-md-3"><div class="vh-kpi-card"><div class="vh-kpi-label">Bookings in Period</div><div class="vh-kpi-value">${rep.totalBookingsInPeriod}</div></div></div>
          <div class="col-6 col-md-3"><div class="vh-kpi-card"><div class="vh-kpi-label">Net Rental Revenue</div><div class="vh-kpi-value fs-4 text-success">${formatCurrency(rep.netRentalRevenue)}</div></div></div>
          <div class="col-6 col-md-3"><div class="vh-kpi-card"><div class="vh-kpi-label">Maintenance Cost</div><div class="vh-kpi-value fs-4 text-danger">${formatCurrency(rep.totalMaintenanceCost)}</div></div></div>
          <div class="col-6 col-md-3"><div class="vh-kpi-card"><div class="vh-kpi-label">Estimated Net Profit</div><div class="vh-kpi-value fs-4 text-primary">${formatCurrency(rep.estimatedNetProfit)}</div></div></div>
        `;
        document.getElementById('report-rows-body').innerHTML = rep.bookings.map(b => `
          <tr>
            <td><strong>${escapeHtml(b.bookingReference)}</strong></td>
            <td>${escapeHtml(b.customerName)}</td>
            <td>${escapeHtml(b.vehicleName)}</td>
            <td class="small">${formatDate(b.pickupDate)} &rarr; ${formatDate(b.returnDate)}</td>
            <td><span class="${badgeClass(b.status)}">${escapeHtml(b.status)}</span></td>
            <td>${formatCurrency(b.baseAmount)}</td>
            <td>${formatCurrency(b.discountAmount)}</td>
            <td>${formatCurrency(b.taxAmount)}</td>
            <td class="fw-bold">${formatCurrency(b.finalAmount)}</td>
            <td>${formatCurrency(b.refundAmount)}</td>
          </tr>
        `).join('') || '<tr><td colspan="10" class="text-center py-4 text-muted">No bookings in selected date range.</td></tr>';
    } catch (err) { showToast(err.message, 'error'); }
}

function downloadReportCsv() {
    const from = document.getElementById('report-from').value;
    const to = document.getElementById('report-to').value;
    window.location.href = `${API_BASE}/api/admin/reports/revenue/csv?from=${from}&to=${to}`;
}
