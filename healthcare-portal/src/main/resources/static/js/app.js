// Shared API client & auth helpers used across all pages.
const API_BASE = '/api';

const Auth = {
    saveSession(loginResponse) {
        localStorage.setItem('token', loginResponse.token);
        localStorage.setItem('username', loginResponse.username);
        localStorage.setItem('fullName', loginResponse.fullName);
        localStorage.setItem('role', loginResponse.role);
    },
    getToken() { return localStorage.getItem('token'); },
    getRole() { return localStorage.getItem('role'); },
    getFullName() { return localStorage.getItem('fullName'); },
    logout() {
        localStorage.clear();
        window.location.href = '/login.html';
    },
    requireRole(expectedRole) {
        const token = this.getToken();
        const role = this.getRole();
        if (!token || role !== expectedRole) {
            window.location.href = '/login.html';
        }
    }
};

async function apiRequest(path, options = {}) {
    const headers = Object.assign(
        { 'Content-Type': 'application/json' },
        options.headers || {}
    );
    const token = Auth.getToken();
    if (token) headers['Authorization'] = `Bearer ${token}`;

    const response = await fetch(`${API_BASE}${path}`, { ...options, headers });

    if (response.status === 401 || response.status === 403) {
        if (path !== '/auth/login') {
            Auth.logout();
        }
    }

    let body = null;
    try { body = await response.json(); } catch (e) { /* no body */ }

    if (!response.ok) {
        const message = body && body.message ? body.message : `Request failed (${response.status})`;
        throw new Error(message);
    }
    return body;
}

const Api = {
    login: (username, password) =>
        apiRequest('/auth/login', { method: 'POST', body: JSON.stringify({ username, password }) }),

    searchMembers: (q = '') =>
        apiRequest(`/members?q=${encodeURIComponent(q)}&size=50`),

    getMember: (id) => apiRequest(`/members/${id}`),

    createMember: (member) =>
        apiRequest('/members', { method: 'POST', body: JSON.stringify(member) }),

    getMedicalHistory: (memberId) =>
        apiRequest(`/medical-history/member/${memberId}`),

    addMedicalHistoryEntry: (entry) =>
        apiRequest('/medical-history', { method: 'POST', body: JSON.stringify(entry) }),

    listUsers: () => apiRequest('/admin/users'),

    createUser: (user) =>
        apiRequest('/admin/users', { method: 'POST', body: JSON.stringify(user) }),
};
