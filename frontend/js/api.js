const API_BASE = window.location.port === '8080' || window.location.port === ''
    ? ''
    : 'http://localhost:8080';

async function apiFetch(path, options = {}) {
    const config = {
        credentials: 'include',
        headers: {
            'Content-Type': 'application/json',
            ...(options.headers || {})
        },
        ...options
    };

    const response = await fetch(`${API_BASE}${path}`, config);
    const contentType = response.headers.get('content-type') || '';

    if (!response.ok) {
        let message = `Request failed (${response.status})`;
        if (contentType.includes('application/json')) {
            const errBody = await response.json().catch(() => null);
            if (errBody) {
                if (errBody.fieldErrors) {
                    const details = Object.entries(errBody.fieldErrors)
                        .map(([k, v]) => `${k}: ${v}`)
                        .join(' | ');
                    message = details || errBody.message || message;
                } else if (errBody.message) {
                    message = errBody.message;
                }
            }
        }
        const err = new Error(message);
        err.status = response.status;
        throw err;
    }

    if (response.status === 204) {
        return null;
    }
    if (contentType.includes('application/json')) {
        return response.json();
    }
    return response.text();
}

async function getSession() {
    return apiFetch('/api/auth/session');
}

async function requireAuth(requiredRole = null) {
    const session = await getSession();
    if (!session.authenticated || !session.user) {
        const redirectTarget = requiredRole === 'ADMIN' ? '/admin-login.html' : '/login.html';
        window.location.href = `${redirectTarget}?redirect=${encodeURIComponent(window.location.pathname + window.location.search)}`;
        return null;
    }
    if (requiredRole && session.user.role !== requiredRole) {
        window.location.href = session.user.role === 'ADMIN' ? '/admin-dashboard.html' : '/customer-dashboard.html';
        return null;
    }
    return session.user;
}

function formatCurrency(amount) {
    const num = Number(amount || 0);
    return new Intl.NumberFormat('en-IN', {
        style: 'currency',
        currency: 'INR',
        maximumFractionDigits: 2
    }).format(num);
}

function formatDate(dateStr) {
    if (!dateStr) return '-';
    const d = new Date(dateStr);
    if (Number.isNaN(d.getTime())) return dateStr;
    return d.toLocaleDateString('en-IN', { day: '2-digit', month: 'short', year: 'numeric' });
}

function badgeClass(value) {
    if (!value) return 'vh-badge';
    return `vh-badge vh-badge-${String(value).toLowerCase()}`;
}

function escapeHtml(str) {
    if (str === null || str === undefined) return '';
    return String(str)
        .replace(/&/g, '&amp;')
        .replace(/</g, '&lt;')
        .replace(/>/g, '&gt;')
        .replace(/"/g, '&quot;')
        .replace(/'/g, '&#39;');
}

function showToast(message, type = 'info') {
    let container = document.getElementById('vh-toast-container');
    if (!container) {
        container = document.createElement('div');
        container.id = 'vh-toast-container';
        document.body.appendChild(container);
    }
    const toast = document.createElement('div');
    toast.className = `vh-toast ${type}`;
    toast.textContent = message;
    container.appendChild(toast);
    setTimeout(() => {
        toast.remove();
    }, 4200);
}

function todayIso() {
    const d = new Date();
    const offset = d.getTimezoneOffset();
    const local = new Date(d.getTime() - offset * 60000);
    return local.toISOString().split('T')[0];
}
