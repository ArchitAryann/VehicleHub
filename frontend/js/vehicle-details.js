document.addEventListener('DOMContentLoaded', async () => {
    await renderNavbar('vehicles');
    renderFooter();

    const params = new URLSearchParams(window.location.search);
    const vehicleId = params.get('id');
    if (!vehicleId) {
        document.getElementById('details-root').innerHTML = '<div class="alert alert-danger">Missing vehicle ID.</div>';
        return;
    }

    await loadVehicleDetails(vehicleId, params.get('pickupDate'), params.get('returnDate'));
});

async function loadVehicleDetails(vehicleId, initialPickup, initialReturn) {
    const root = document.getElementById('details-root');
    try {
        const [v, blockedDates, reviews] = await Promise.all([
            apiFetch(`/api/vehicles/${vehicleId}`),
            apiFetch(`/api/vehicles/${vehicleId}/blocked-dates`),
            apiFetch(`/api/reviews/vehicle/${vehicleId}`)
        ]);

        document.getElementById('breadcrumb-vehicle').textContent = `${v.brand} ${v.model}`;
        const gallery = v.images && v.images.length
            ? v.images
            : [{ imageUrl: v.primaryImageUrl || '/assets/vehicles/car-sedan.svg', caption: 'Primary View' }];

        const today = todayIso();

        root.innerHTML = `
          <div class="row g-4">
            <div class="col-lg-7">
              <div class="vh-card p-3 mb-4">
                <img id="main-vehicle-image" src="${escapeHtml(gallery[0].imageUrl)}"
                     class="w-100 rounded-3" style="height: 360px; object-fit: cover; background: #0B1F3A;"
                     alt="${escapeHtml(v.brand + ' ' + v.model)}" />
                ${gallery.length > 1 ? `
                  <div class="d-flex gap-2 mt-3 overflow-auto">
                    ${gallery.map((img, idx) => `
                      <img src="${escapeHtml(img.imageUrl)}"
                           class="rounded border gallery-thumb ${idx === 0 ? 'border-primary border-2' : ''}"
                           style="width: 110px; height: 70px; object-fit: cover; cursor: pointer;"
                           data-url="${escapeHtml(img.imageUrl)}" />
                    `).join('')}
                  </div>` : ''}
              </div>

              <div class="vh-card p-4 mb-4">
                <div class="d-flex justify-content-between align-items-start flex-wrap gap-2 mb-3">
                  <div>
                    <span class="text-primary fw-bold small">${escapeHtml(v.category)} &bull; ${escapeHtml(v.registrationNumber)}</span>
                    <h2 class="fw-bold mb-1">${escapeHtml(v.brand)} ${escapeHtml(v.model)}</h2>
                    <div class="text-muted small"><i class="bi bi-geo-alt me-1"></i>${escapeHtml(v.locationName)}, ${escapeHtml(v.locationCity)}</div>
                  </div>
                  <span class="${badgeClass(v.status)} fs-6">${escapeHtml(v.status)}</span>
                </div>
                <p class="text-secondary">${escapeHtml(v.description || 'Well-maintained vehicle ready for city and highway trips.')}</p>

                <div class="row g-3 mt-2">
                  <div class="col-6 col-md-3"><div class="p-3 bg-light rounded-3"><div class="small text-muted">Fuel</div><div class="fw-bold">${escapeHtml(v.fuelType)}</div></div></div>
                  <div class="col-6 col-md-3"><div class="p-3 bg-light rounded-3"><div class="small text-muted">Transmission</div><div class="fw-bold">${escapeHtml(v.transmission)}</div></div></div>
                  <div class="col-6 col-md-3"><div class="p-3 bg-light rounded-3"><div class="small text-muted">Seating</div><div class="fw-bold">${v.seatingCapacity} Persons</div></div></div>
                  <div class="col-6 col-md-3"><div class="p-3 bg-light rounded-3"><div class="small text-muted">Mileage</div><div class="fw-bold">${escapeHtml(v.mileage)}</div></div></div>
                </div>
              </div>

              <!-- Customer Reviews -->
              <div class="vh-card p-4">
                <div class="d-flex justify-content-between align-items-center mb-3">
                  <h5 class="fw-bold mb-0">Customer Reviews (${reviews.length})</h5>
                  <span class="fw-bold text-warning"><i class="bi bi-star-fill"></i> ${v.averageRating || 'New'} / 5</span>
                </div>
                ${reviews.length ? reviews.map(r => `
                  <div class="border-top pt-3 mt-3">
                    <div class="d-flex justify-content-between">
                      <strong>${escapeHtml(r.title)}</strong>
                      <span class="text-warning small">${'★'.repeat(r.rating)}${'☆'.repeat(5 - r.rating)}</span>
                    </div>
                    <p class="small text-secondary mb-1 mt-1">${escapeHtml(r.comment)}</p>
                    <div class="small text-muted">By ${escapeHtml(r.customerName)} &bull; ${formatDate(r.createdAt)}</div>
                  </div>
                `).join('') : '<p class="text-muted small mb-0">No reviews yet for this vehicle.</p>'}
              </div>
            </div>

            <!-- Availability & Booking Box -->
            <div class="col-lg-5">
              <div class="vh-card p-4 sticky-top" style="top: 84px;">
                <div class="d-flex justify-content-between align-items-baseline border-bottom pb-3 mb-3">
                  <div>
                    <span class="fs-2 fw-bold text-dark">${formatCurrency(v.pricePerDay)}</span>
                    <span class="text-muted">/day</span>
                  </div>
                  <div class="small text-muted">Deposit: <strong>${formatCurrency(v.securityDeposit)}</strong></div>
                </div>

                <h6 class="fw-bold mb-3">Check Date Availability &amp; Estimate</h6>
                <div class="row g-2 mb-3">
                  <div class="col-6">
                    <label class="form-label small fw-semibold">Pickup Date</label>
                    <input type="date" id="avail-pickup" class="form-control" min="${today}" value="${escapeHtml(initialPickup || today)}" />
                  </div>
                  <div class="col-6">
                    <label class="form-label small fw-semibold">Return Date</label>
                    <input type="date" id="avail-return" class="form-control" min="${today}" value="${escapeHtml(initialReturn || today)}" />
                  </div>
                </div>
                <button id="check-avail-btn" class="btn btn-outline-primary w-100 mb-3">Check Availability</button>

                <div id="avail-result" class="mb-3"></div>

                ${blockedDates.length ? `
                  <div class="bg-light rounded-3 p-3 mb-3">
                    <div class="small fw-bold text-muted mb-1">Upcoming Reserved / Maintenance Dates</div>
                    ${blockedDates.map(b => `
                      <div class="small text-secondary">&bull; ${formatDate(b.startDate)} to ${formatDate(b.endDate)} <span class="badge bg-secondary ms-1">${escapeHtml(b.reason)}</span></div>
                    `).join('')}
                  </div>` : ''}

                <button id="proceed-book-btn" class="btn btn-vh-primary w-100 py-2 fs-6" ${v.status !== 'AVAILABLE' ? 'disabled' : ''}>
                  ${v.status === 'AVAILABLE' ? 'Proceed to Book Vehicle' : 'Currently Unavailable (' + escapeHtml(v.status) + ')'}
                </button>
              </div>
            </div>
          </div>
        `;

        document.querySelectorAll('.gallery-thumb').forEach(thumb => {
            thumb.addEventListener('click', () => {
                document.getElementById('main-vehicle-image').src = thumb.dataset.url;
                document.querySelectorAll('.gallery-thumb').forEach(t => t.classList.remove('border-primary', 'border-2'));
                thumb.classList.add('border-primary', 'border-2');
            });
        });

        const pInput = document.getElementById('avail-pickup');
        const rInput = document.getElementById('avail-return');
        pInput.addEventListener('change', () => {
            rInput.min = pInput.value || today;
            if (rInput.value < pInput.value) rInput.value = pInput.value;
        });

        async function runAvailabilityCheck() {
            const box = document.getElementById('avail-result');
            if (!pInput.value || !rInput.value) return;
            try {
                const res = await apiFetch(`/api/vehicles/${vehicleId}/availability?pickupDate=${pInput.value}&returnDate=${rInput.value}`);
                if (res.available) {
                    box.innerHTML = `
                      <div class="alert alert-success small mb-0">
                        <div class="fw-bold mb-1"><i class="bi bi-check-circle-fill me-1"></i>${escapeHtml(res.reason)}</div>
                        <div>Duration: <strong>${res.totalDays} day(s)</strong></div>
                        <div>Base Rental: ${formatCurrency(res.baseAmount)} + GST (18%): ${formatCurrency(res.taxAmount)}</div>
                        <div>Refundable Deposit: ${formatCurrency(res.securityDeposit)}</div>
                        <div class="mt-1 fw-bold text-dark">Estimated Total (incl. Deposit): ${formatCurrency(res.payableNowWithDeposit)}</div>
                      </div>`;
                } else {
                    box.innerHTML = `<div class="alert alert-warning small mb-0"><i class="bi bi-exclamation-triangle me-1"></i>${escapeHtml(res.reason)}</div>`;
                }
            } catch (err) {
                box.innerHTML = `<div class="alert alert-danger small mb-0">${escapeHtml(err.message)}</div>`;
            }
        }

        document.getElementById('check-avail-btn').addEventListener('click', runAvailabilityCheck);
        document.getElementById('proceed-book-btn').addEventListener('click', () => {
            window.location.href = `/booking.html?vehicleId=${vehicleId}&pickupDate=${encodeURIComponent(pInput.value)}&returnDate=${encodeURIComponent(rInput.value)}`;
        });

        await runAvailabilityCheck();
    } catch (err) {
        root.innerHTML = `<div class="alert alert-danger">${escapeHtml(err.message)}</div>`;
    }
}
