let allVehicles = [];
let appliedCouponCode = null;
let appliedDiscount = 0;
let currentAvailability = null;

document.addEventListener('DOMContentLoaded', async () => {
    await renderNavbar('vehicles');
    renderFooter();
    const user = await requireAuth();
    if (!user) return;

    const params = new URLSearchParams(window.location.search);
    const today = todayIso();

    const pInput = document.getElementById('pickup-date');
    const rInput = document.getElementById('return-date');
    pInput.min = today;
    rInput.min = today;
    pInput.value = params.get('pickupDate') || today;
    rInput.value = params.get('returnDate') || pInput.value;

    pInput.addEventListener('change', () => {
        rInput.min = pInput.value || today;
        if (rInput.value < pInput.value) rInput.value = pInput.value;
        resetCoupon();
        refreshQuote();
    });
    rInput.addEventListener('change', () => {
        resetCoupon();
        refreshQuote();
    });

    await Promise.all([loadVehiclesDropdown(params.get('vehicleId')), loadLocationsDropdown()]);

    document.getElementById('vehicle-select').addEventListener('change', () => {
        resetCoupon();
        renderVehiclePreview();
        refreshQuote();
    });

    document.getElementById('apply-coupon-btn').addEventListener('click', applyCoupon);
    document.getElementById('booking-form').addEventListener('submit', submitBooking);

    renderVehiclePreview();
    await refreshQuote();
});

async function loadVehiclesDropdown(preselectedId) {
    allVehicles = await apiFetch('/api/vehicles');
    const select = document.getElementById('vehicle-select');
    const available = allVehicles.filter(v => v.status === 'AVAILABLE');
    const list = available.length ? available : allVehicles;
    select.innerHTML = list.map(v => `
      <option value="${v.id}">${escapeHtml(v.brand)} ${escapeHtml(v.model)} (${escapeHtml(v.category)}) — ${formatCurrency(v.pricePerDay)}/day</option>
    `).join('');
    if (preselectedId && list.some(v => String(v.id) === String(preselectedId))) {
        select.value = preselectedId;
    }
}

async function loadLocationsDropdown() {
    const locations = await apiFetch('/api/locations');
    const html = locations.map(l => `<option value="${l.id}">${escapeHtml(l.city)} — ${escapeHtml(l.name)}</option>`).join('');
    document.getElementById('pickup-location').innerHTML = html;
    document.getElementById('return-location').innerHTML = html;
}

function renderVehiclePreview() {
    const id = document.getElementById('vehicle-select').value;
    const v = allVehicles.find(x => String(x.id) === String(id));
    const preview = document.getElementById('vehicle-preview');
    if (!v) {
        preview.innerHTML = '<div class="text-muted small">Select a vehicle</div>';
        return;
    }
    document.getElementById('pickup-location').value = v.locationId;
    document.getElementById('return-location').value = v.locationId;
    preview.innerHTML = `
      <img src="${escapeHtml(v.primaryImageUrl || '/assets/vehicles/car-sedan.svg')}"
           class="rounded-3" style="width: 96px; height: 64px; object-fit: cover; background: #0B1F3A;" />
      <div>
        <div class="fw-bold">${escapeHtml(v.brand)} ${escapeHtml(v.model)}</div>
        <div class="small text-muted">${escapeHtml(v.category)} &bull; ${escapeHtml(v.fuelType)} &bull; ${escapeHtml(v.transmission)}</div>
      </div>
    `;
}

function resetCoupon() {
    appliedCouponCode = null;
    appliedDiscount = 0;
    document.getElementById('coupon-feedback').textContent = '';
}

async function refreshQuote() {
    const vehicleId = document.getElementById('vehicle-select').value;
    const pDate = document.getElementById('pickup-date').value;
    const rDate = document.getElementById('return-date').value;
    const banner = document.getElementById('availability-banner');
    const btn = document.getElementById('confirm-booking-btn');

    if (!vehicleId || !pDate || !rDate) return;

    try {
        const res = await apiFetch(`/api/vehicles/${vehicleId}/availability?pickupDate=${pDate}&returnDate=${rDate}`);
        currentAvailability = res;

        if (res.available) {
            banner.innerHTML = `<div class="alert alert-success small py-2 mb-0"><i class="bi bi-check-circle-fill me-1"></i>${escapeHtml(res.reason)}</div>`;
            btn.disabled = false;
        } else {
            banner.innerHTML = `<div class="alert alert-danger small py-2 mb-0"><i class="bi bi-x-circle-fill me-1"></i>${escapeHtml(res.reason)}</div>`;
            btn.disabled = true;
        }

        updateSummaryNumbers(res);
    } catch (err) {
        banner.innerHTML = `<div class="alert alert-danger small py-2 mb-0">${escapeHtml(err.message)}</div>`;
        btn.disabled = true;
    }
}

function updateSummaryNumbers(res, couponResp = null) {
    document.getElementById('sum-days').textContent = `${res.totalDays} day(s)`;
    document.getElementById('sum-rate').textContent = formatCurrency(res.dailyRate);
    document.getElementById('sum-base').textContent = formatCurrency(res.baseAmount);

    const discount = couponResp ? Number(couponResp.discountAmount) : appliedDiscount;
    const tax = couponResp ? Number(couponResp.taxAmount) : Number(res.taxAmount);
    const rentalTotal = couponResp ? Number(couponResp.finalRentalAmount) : Number(res.rentalTotalWithTax);
    const deposit = Number(res.securityDeposit);

    document.getElementById('sum-discount').textContent = `- ${formatCurrency(discount)}`;
    document.getElementById('sum-tax').textContent = formatCurrency(tax);
    document.getElementById('sum-deposit').textContent = formatCurrency(deposit);
    document.getElementById('sum-total').textContent = formatCurrency(rentalTotal + deposit);
}

async function applyCoupon() {
    const codeInput = document.getElementById('coupon-code');
    const feedback = document.getElementById('coupon-feedback');
    const code = codeInput.value.trim().toUpperCase();
    if (!code) {
        resetCoupon();
        if (currentAvailability) updateSummaryNumbers(currentAvailability);
        return;
    }
    if (!currentAvailability) return;

    try {
        const res = await apiFetch('/api/coupons/validate', {
            method: 'POST',
            body: JSON.stringify({
                code,
                baseAmount: currentAvailability.baseAmount
            })
        });
        appliedCouponCode = res.code;
        appliedDiscount = Number(res.discountAmount);
        feedback.className = 'small mt-1 text-success fw-semibold';
        feedback.textContent = `${res.code}: ${res.message}`;
        updateSummaryNumbers(currentAvailability, res);
    } catch (err) {
        resetCoupon();
        feedback.className = 'small mt-1 text-danger';
        feedback.textContent = err.message;
        if (currentAvailability) updateSummaryNumbers(currentAvailability);
    }
}

async function submitBooking(e) {
    e.preventDefault();
    const alertBox = document.getElementById('booking-alert');
    const btn = document.getElementById('confirm-booking-btn');
    alertBox.className = 'alert d-none';
    btn.disabled = true;
    btn.textContent = 'Locking vehicle & creating booking...';

    try {
        const booking = await apiFetch('/api/bookings', {
            method: 'POST',
            body: JSON.stringify({
                vehicleId: Number(document.getElementById('vehicle-select').value),
                pickupLocationId: Number(document.getElementById('pickup-location').value),
                returnLocationId: Number(document.getElementById('return-location').value),
                pickupDate: document.getElementById('pickup-date').value,
                returnDate: document.getElementById('return-date').value,
                couponCode: appliedCouponCode || null,
                notes: document.getElementById('booking-notes').value
            })
        });
        window.location.href = `/payment.html?bookingId=${booking.id}`;
    } catch (err) {
        alertBox.className = 'alert alert-danger';
        alertBox.textContent = err.message;
        btn.disabled = false;
        btn.innerHTML = 'Confirm Booking &amp; Proceed to Payment <i class="bi bi-arrow-right ms-1"></i>';
        await refreshQuote();
    }
}
