async function renderNavbar(activePage = '') {
    const navContainer = document.getElementById('vh-navbar-root');
    if (!navContainer) return;

    let user = null;
    try {
        const session = await getSession();
        if (session.authenticated) {
            user = session.user;
        }
    } catch (e) {
        console.warn('Session check failed:', e);
    }

    const dashboardLink = user
        ? (user.role === 'ADMIN' ? '/admin-dashboard.html' : '/customer-dashboard.html')
        : '/login.html';

    navContainer.innerHTML = `
      <nav class="navbar navbar-expand-lg navbar-dark vh-navbar sticky-top">
        <div class="container">
          <a class="navbar-brand" href="/index.html">
            <span class="vh-brand-dot"></span> VehicleHub
          </a>
          <button class="navbar-toggler" type="button" data-bs-toggle="collapse" data-bs-target="#vhMainNav">
            <span class="navbar-toggler-icon"></span>
          </button>
          <div class="collapse navbar-collapse" id="vhMainNav">
            <ul class="navbar-nav me-auto mb-2 mb-lg-0">
              <li class="nav-item">
                <a class="nav-link ${activePage === 'home' ? 'active' : ''}" href="/index.html">Home</a>
              </li>
              <li class="nav-item">
                <a class="nav-link ${activePage === 'vehicles' ? 'active' : ''}" href="/vehicles.html">Fleet</a>
              </li>
              ${user ? `
              <li class="nav-item">
                <a class="nav-link ${activePage === 'dashboard' ? 'active' : ''}" href="${dashboardLink}">
                  ${user.role === 'ADMIN' ? 'Admin Console' : 'My Dashboard'}
                </a>
              </li>` : ''}
            </ul>
            <div class="d-flex align-items-center gap-2">
              ${user ? `
                <span class="text-light small me-2 d-none d-md-inline">
                  <i class="bi bi-person-circle me-1"></i>${escapeHtml(user.fullName)}
                  <span class="badge bg-primary ms-1">${escapeHtml(user.role)}</span>
                </span>
                <button id="vh-logout-btn" class="btn btn-outline-light btn-sm">Sign Out</button>
              ` : `
                <a href="/login.html" class="btn btn-outline-light btn-sm">Sign In</a>
                <a href="/register.html" class="btn btn-vh-primary btn-sm">Register</a>
                <a href="/admin-login.html" class="btn btn-link text-info text-decoration-none btn-sm">Admin</a>
              `}
            </div>
          </div>
        </div>
      </nav>
    `;

    const logoutBtn = document.getElementById('vh-logout-btn');
    if (logoutBtn) {
        logoutBtn.addEventListener('click', async () => {
            try {
                await apiFetch('/api/auth/logout', { method: 'POST' });
                window.location.href = '/index.html';
            } catch (err) {
                showToast(err.message, 'error');
            }
        });
    }
    return user;
}

function renderFooter() {
    const footerRoot = document.getElementById('vh-footer-root');
    if (!footerRoot) return;
    footerRoot.innerHTML = `
      <footer class="vh-footer">
        <div class="container">
          <div class="row g-4 align-items-center">
            <div class="col-md-6">
              <div class="fw-bold text-white fs-5 mb-1"><span class="vh-brand-dot me-1"></span> VehicleHub</div>
              <p class="small mb-0 text-white-50">Full-stack Vehicle Rental Management System powered by Java 21, Spring Boot 3, Hibernate &amp; MySQL 8.</p>
            </div>
            <div class="col-md-6 text-md-end small">
              <a href="/vehicles.html" class="text-white-50 text-decoration-none me-3">Browse Fleet</a>
              <a href="/login.html" class="text-white-50 text-decoration-none me-3">Customer Login</a>
              <a href="/admin-login.html" class="text-white-50 text-decoration-none">Admin Portal</a>
              <div class="mt-2 text-white-50">&copy; ${new Date().getFullYear()} VehicleHub Mobility. All rights reserved.</div>
            </div>
          </div>
        </div>
      </footer>
    `;
}
