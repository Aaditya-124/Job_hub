// Common application functions for JobHub System

const API_BASE = '/api';

// Check auth state and return current user
async function getCurrentUser() {
    try {
        const response = await fetch(`${API_BASE}/auth/me`);
        if (response.ok) {
            return await response.json();
        }
    } catch (e) {
        console.error("Auth check failed", e);
    }
    return null;
}

// Global logout function
async function logout() {
    try {
        const response = await fetch(`${API_BASE}/auth/logout`, { method: 'POST' });
        if (response.ok) {
            showToast("Logged out successfully", "success");
            setTimeout(() => { window.location.href = '/index.html'; }, 1000);
        }
    } catch (e) {
        console.error("Logout failed", e);
    }
}

// Redirect if not logged in or doesn't match role
async function checkAuthAndRedirect(allowedRoles = []) {
    const user = await getCurrentUser();
    if (!user) {
        window.location.href = '/login.html';
        return null;
    }
    if (allowedRoles.length > 0 && !allowedRoles.includes(user.getRole ? user.getRole() : user.role)) {
        // Redirect to their respective dashboards
        const role = user.role;
        if (role === 'JOB_SEEKER') window.location.href = '/seeker-dashboard.html';
        else if (role === 'RECRUITER') window.location.href = '/recruiter-dashboard.html';
        else if (role === 'ADMIN') window.location.href = '/admin-dashboard.html';
        else window.location.href = '/index.html';
        return null;
    }
    return user;
}

// Floating Toast Notification
function showToast(message, type = 'success') {
    let toastContainer = document.getElementById('toast-container');
    if (!toastContainer) {
        toastContainer = document.createElement('div');
        toastContainer.id = 'toast-container';
        toastContainer.style.position = 'fixed';
        toastContainer.style.top = '20px';
        toastContainer.style.right = '20px';
        toastContainer.style.zIndex = '9999';
        document.body.appendChild(toastContainer);
    }

    const toast = document.createElement('div');
    toast.className = `alert alert-${type === 'error' ? 'danger' : type} alert-dismissible fade show shadow-lg border-0`;
    toast.style.minWidth = '280px';
    toast.style.borderRadius = '12px';
    toast.style.paddingRight = '3rem';
    toast.innerHTML = `
        <div class="d-flex align-items-center">
            <i class="fas ${type === 'success' ? 'fa-check-circle text-success' : 'fa-exclamation-circle text-danger'} me-2 fs-5"></i>
            <div>${message}</div>
        </div>
        <button type="button" class="btn-close" data-bs-dismiss="alert" aria-label="Close"></button>
    `;

    toastContainer.appendChild(toast);
    setTimeout(() => {
        const bsAlert = new bootstrap.Alert(toast);
        bsAlert.close();
    }, 4000);
}

// Helper to format date strings
function formatDate(dateStr) {
    if (!dateStr) return '';
    const date = new Date(dateStr);
    return date.toLocaleDateString('en-IN', {
        day: 'numeric',
        month: 'short',
        year: 'numeric'
    });
}

// Header Navigation rendering
async function initNavbar() {
    const navRight = document.getElementById('navbar-auth-section');
    if (!navRight) return;

    const user = await getCurrentUser();
    if (user) {
        let dashboardUrl = '/seeker-dashboard.html';
        if (user.role === 'RECRUITER') dashboardUrl = '/recruiter-dashboard.html';
        else if (user.role === 'ADMIN') dashboardUrl = '/admin-dashboard.html';

        navRight.innerHTML = `
            <div class="dropdown align-items-center d-flex">
                <a href="#" class="d-flex align-items-center text-decoration-none dropdown-toggle text-dark" id="userDropdown" data-bs-toggle="dropdown" aria-expanded="false">
                    <img src="${user.profilePicture || '/uploads/photos/image3.jpg'}" alt="${user.fullName}" class="rounded-circle me-2 border border-2 border-primary-subtle" style="width: 38px; height: 38px; object-fit: cover;">
                    <span class="fw-semibold d-none d-sm-inline">${user.fullName}</span>
                </a>
                <ul class="dropdown-menu dropdown-menu-end shadow-lg border-0 rounded-3 mt-2" aria-labelledby="userDropdown">
                    <li><a class="dropdown-item py-2 fw-medium" href="${dashboardUrl}"><i class="fas fa-columns me-2 text-primary"></i>Dashboard</a></li>
                    <li><hr class="dropdown-divider"></li>
                    <li><a class="dropdown-item py-2 text-danger fw-medium" href="#" onclick="logout(); return false;"><i class="fas fa-sign-out-alt me-2"></i>Sign Out</a></li>
                </ul>
            </div>
        `;
    } else {
        navRight.innerHTML = `
            <a href="/login.html" class="btn btn-outline-primary me-2 px-4 rounded-pill fw-medium transition-all btn-hover-grow">Login</a>
            <a href="/register.html" class="btn btn-primary px-4 rounded-pill fw-medium transition-all btn-hover-grow"><i class="fas fa-user-plus me-1"></i> Register</a>
        `;
    }
}

// Initialize notification counts for dashboards
async function initDashboardNotifications(userId) {
    const notifyBadge = document.getElementById('notification-badge');
    const notifyCount = document.getElementById('notification-count');
    if (!notifyBadge) return;

    try {
        const response = await fetch(`${API_BASE}/admin/notifications/unread`);
        if (response.ok) {
            const data = await response.json();
            const count = data.unreadCount;
            if (count > 0) {
                notifyBadge.textContent = count;
                notifyBadge.classList.remove('d-none');
                if (notifyCount) notifyCount.textContent = count;
            } else {
                notifyBadge.classList.add('d-none');
                if (notifyCount) notifyCount.textContent = '0';
            }
        }
    } catch (e) {
        console.error("Failed to load notifications count", e);
    }
}
