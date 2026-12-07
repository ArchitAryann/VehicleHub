document.addEventListener('DOMContentLoaded', async () => {
    await renderNavbar('vehicles');
    renderFooter();

    const today = todayIso();
    const pickupEl = document.getElementById('filter-pickup');
    const returnEl = document.getElementById('filter-return');
    pickupEl.min = today;
    returnEl.min = today;
    pickupEl.addEventListener('change', () => {
        if (pickupEl.value) {
            returnEl.min = pickupEl.value;
            if (returnEl.value && returnEl.value < pickupEl.value) {
                returnEl.value = pickupEl.value;
            }
        }
    });

    await loadLocationFilter();

    // Hydrate from URL query params
    const urlParams = new URLSearchParams(window.location.search);
    if (urlParams.get('category')) document.getElementById('filter-category').value = urlParams.get('category');
    if (urlParams.get('locationId')) document.getElementById('filter-location').value = urlParams.get('locationId');
    if (urlParams.get('keyword')) document.getElementById('filter-keyword').value = urlParams.get('keyword');
    if (urlParams.get('pickupDate')) pickupEl.value = urlParams.get('pickupDate');
    if (urlParams.get('returnDate')) returnEl.value = urlParams.get('returnDate');

    document.getElementById('filter-form').addEventListener('submit', (e) => {
        e.preventDefault();
        fetchAndRenderVehicles();
    });

    document.getElementById('reset-filters-btn').addEventListener('click', () => {
        document.getElementById('filter-form').reset();
        window.history.replaceState({}, '', '/vehicles.html');
        fetchAndRenderVehicles();
    });

    await fetchAndRenderVehicles();
});

async function loadLocationFilter() {
    try {
        const locations = await apiFetch('/api/locations');
        const select = document.getElementById('filter-location');
        locations.forEach(loc => {
            const opt = document.createElement('option');
            opt.value = loc.id;
            opt.textContent = `${loc.city} — ${loc.name}`;
            select.appendChild(opt);
        });
    } catch (err) {
        console.error(err);
    }
}

async function fetchAndRenderVehicles() {
    const grid = document.getElementById('vehicles-grid');
    const countBadge = document.getElementById('fleet-count-badge');
    grid.innerHTML = '<div class="col-12 text-center py-5 text-muted">Searching vehicles...</div>';

    const params = new URLSearchParams();
    const keyword = document.getElementById('filter-keyword').value.trim();
    const category = document.getElementById('filter-category').value;
    const locationId = document.getElementById('filter-location').value;
    const minPrice = document.getElementById('filter-min-price').value;
    const maxPrice = document.getElementById('filter-max-price').value;
    const pickupDate = document.getElementById('filter-pickup').value;
    const returnDate = document.getElementById('filter-return').value;

    if (keyword) params.set('keyword', keyword);
    if (category) params.set('category', category);
    if (locationId) params.set('locationId', locationId);
    if (minPrice) params.set('minPrice', minPrice);
    if (maxPrice) params.set('maxPrice', maxPrice);
    if (pickupDate && returnDate) {
        params.set('pickupDate', pickupDate);
        params.set('returnDate', returnDate);
    } else if (pickupDate || returnDate) {
        showToast('Please select both pickup and return dates to filter by date availability.', 'error');
    }

    try {
        const vehicles = await apiFetch(`/api/vehicles?${params.toString()}`);
        countBadge.textContent = `${vehicles.length} Vehicle(s)`;

        if (!vehicles.length) {
            grid.innerHTML = `
              <div class="col-12">
                <div class="vh-card p-5 text-center">
                  <i class="bi bi-car-front fs-1 text-muted"></i>
                  <h5 class="mt-3 fw-bold">No matching vehicles found</h5>
                  <p class="text-muted small mb-0">Try broadening your price range, changing dates, or clearing filters.</p>
                </div>
              </div>`;
            return;
        }

        const dateQuery = (pickupDate && returnDate)
            ? `&pickupDate=${encodeURIComponent(pickupDate)}&returnDate=${encodeURIComponent(returnDate)}`
            : '';

        grid.innerHTML = vehicles.map(v => `
          <div class="col-md-6 col-xl-4">
            <div class="vh-card vh-card-hover h-100 d-flex flex-column">
              <img src="${escapeHtml(v.primaryImageUrl || '/assets/vehicles/car-sedan.svg')}"
                   class="vh-vehicle-img" alt="${escapeHtml(v.brand + ' ' + v.model)}" />
              <div class="p-3 d-flex flex-column flex-grow-1">
                <div class="d-flex justify-content-between align-items-start mb-1">
                  <div>
                    <span class="text-primary small fw-bold">${escapeHtml(v.category)}</span>
                    <h5 class="fw-bold mb-0">${escapeHtml(v.brand)} ${escapeHtml(v.model)}</h5>
                  </div>
                  <span class="${badgeClass(v.status)}">${escapeHtml(v.status)}</span>
                </div>
                <div class="text-muted small mb-2">
                  <i class="bi bi-geo-alt me-1"></i>${escapeHtml(v.locationCity)} &bull; ${escapeHtml(v.locationName)}
                </div>
                <p class="text-muted small mb-3 flex-grow-1">${escapeHtml((v.description || '').slice(0, 90))}${(v.description || '').length > 90 ? '...' : ''}</p>
                <div class="d-flex flex-wrap gap-1 mb-3">
                  <span class="vh-spec-pill">${escapeHtml(v.fuelType)}</span>
                  <span class="vh-spec-pill">${escapeHtml(v.transmission)}</span>
                  <span class="vh-spec-pill">${escapeHtml(v.mileage)}</span>
                  <span class="vh-spec-pill"><i class="bi bi-star-fill text-warning"></i> ${v.averageRating || 'New'} (${v.reviewCount})</span>
                </div>
                <div class="pt-2 border-top d-flex justify-content-between align-items-center">
                  <div>
                    <span class="fs-5 fw-bold">${formatCurrency(v.pricePerDay)}</span>
                    <span class="text-muted small">/day</span>
                  </div>
                  <div class="d-flex gap-2">
                    <a href="/vehicle-details.html?id=${v.id}${dateQuery}" class="btn btn-outline-primary btn-sm">Details</a>
                    ${v.status === 'AVAILABLE'
                        ? `<a href="/booking.html?vehicleId=${v.id}${dateQuery}" class="btn btn-vh-primary btn-sm">Book</a>`
                        : `<button class="btn btn-secondary btn-sm" disabled>${escapeHtml(v.status)}</button>`}
                  </div>
                </div>
              </div>
            </div>
          </div>
        `).join('');
    } catch (err) {
        countBadge.textContent = 'Error';
        grid.innerHTML = `<div class="col-12"><div class="alert alert-danger">${escapeHtml(err.message)}</div></div>`;
    }
}
