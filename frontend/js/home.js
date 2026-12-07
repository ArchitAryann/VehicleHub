document.addEventListener('DOMContentLoaded', async () => {
    await renderNavbar('home');
    renderFooter();

    const today = todayIso();
    const pickupInput = document.getElementById('hero-pickup');
    const returnInput = document.getElementById('hero-return');
    pickupInput.min = today;
    returnInput.min = today;
    pickupInput.addEventListener('change', () => {
        if (pickupInput.value) {
            returnInput.min = pickupInput.value;
            if (returnInput.value && returnInput.value < pickupInput.value) {
                returnInput.value = pickupInput.value;
            }
        }
    });

    document.getElementById('hero-search-form').addEventListener('submit', (e) => {
        e.preventDefault();
        const params = new URLSearchParams();
        const cat = document.getElementById('hero-category').value;
        const loc = document.getElementById('hero-location').value;
        const pDate = pickupInput.value;
        const rDate = returnInput.value;
        if (cat) params.set('category', cat);
        if (loc) params.set('locationId', loc);
        if (pDate && rDate) {
            params.set('pickupDate', pDate);
            params.set('returnDate', rDate);
        }
        window.location.href = `/vehicles.html?${params.toString()}`;
    });

    await Promise.all([loadLocations(), loadFeaturedVehicles(), loadActiveCoupons()]);
});

async function loadLocations() {
    try {
        const locations = await apiFetch('/api/locations');
        const select = document.getElementById('hero-location');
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

async function loadFeaturedVehicles() {
    const grid = document.getElementById('featured-fleet-grid');
    try {
        const vehicles = await apiFetch('/api/vehicles');
        const featured = vehicles.slice(0, 6);
        if (!featured.length) {
            grid.innerHTML = '<div class="col-12 text-center py-4 text-muted">No vehicles currently listed.</div>';
            return;
        }
        grid.innerHTML = featured.map(v => `
          <div class="col-md-6 col-lg-4">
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
                <div class="d-flex flex-wrap gap-1 mb-3">
                  <span class="vh-spec-pill">${escapeHtml(v.fuelType)}</span>
                  <span class="vh-spec-pill">${escapeHtml(v.transmission)}</span>
                  <span class="vh-spec-pill">${v.seatingCapacity} Seats</span>
                  <span class="vh-spec-pill"><i class="bi bi-star-fill text-warning"></i> ${v.averageRating || 'New'}</span>
                </div>
                <div class="mt-auto pt-2 border-top d-flex justify-content-between align-items-center">
                  <div>
                    <span class="fs-5 fw-bold text-dark">${formatCurrency(v.pricePerDay)}</span>
                    <span class="text-muted small">/day</span>
                  </div>
                  <a href="/vehicle-details.html?id=${v.id}" class="btn btn-vh-primary btn-sm">View Details</a>
                </div>
              </div>
            </div>
          </div>
        `).join('');
    } catch (err) {
        grid.innerHTML = `<div class="col-12 text-center text-danger py-4">Failed to load fleet: ${escapeHtml(err.message)}</div>`;
    }
}

async function loadActiveCoupons() {
    const container = document.getElementById('active-coupons-list');
    try {
        const coupons = await apiFetch('/api/coupons/active');
        if (!coupons.length) {
            container.innerHTML = '<div class="col-12 text-white-50">No active coupons right now.</div>';
            return;
        }
        container.innerHTML = coupons.slice(0, 3).map(c => `
          <div class="col-md-4">
            <div class="p-3 rounded-3 h-100" style="background: rgba(255,255,255,0.1); border: 1px dashed rgba(147,197,253,0.45);">
              <div class="fw-bold text-info fs-6">${escapeHtml(c.code)}</div>
              <div class="small text-white-50 mt-1">${escapeHtml(c.description)}</div>
              <div class="small text-light mt-2">Min rental: ${formatCurrency(c.minBookingAmount)}</div>
            </div>
          </div>
        `).join('');
    } catch (err) {
        container.innerHTML = '';
    }
}
