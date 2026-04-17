const state = {
    user: JSON.parse(localStorage.getItem('user')) || null,
    token: localStorage.getItem('token') || null
};

async function apiRequest(endpoint, method = 'GET', body = null) {
    const headers = { 'Content-Type': 'application/json' };

    if (state.token) {
        headers['Authorization'] = `Bearer ${state.token}`;
    }

    const config = {
        method,
        headers,
        body: body ? JSON.stringify(body) : null
    };

    try {
        const response = await fetch(`http://localhost:8080/api${endpoint}`, config);

        if (response.status === 401) {
            logout();
            throw new Error('Session expired. Please login again.');
        }

        const data = await response.json();
        if (!response.ok) throw new Error(data.error || data.message || 'API request failed');
        return data;
    } catch (err) {
        console.error(err);
        throw err;
    }
}

function updateNav() {
    const nav = document.getElementById('nav-links');
    if (state.user) {
        let links = `<span>Welcome, ${state.user.username} (${state.user.role})</span>`;

        if (state.user.role === 'ADMIN') {
            links += `<a href="admin-dashboard.html">Admin</a>`;
        } else {
            links += `<a href="dashboard.html">Dashboard</a>`;
        }

        links += `<a href="#" onclick="logout()">Logout</a>`;
        nav.innerHTML = links;
    } else {
        nav.innerHTML = `<a href="login.html">Login</a> <a href="register.html">Register</a>`;
    }
}

function logout() {
    localStorage.removeItem('user');
    localStorage.removeItem('token');
    state.user = null;
    state.token = null;
    window.location.href = 'index.html';
}

// Background Image Slider Logic
document.addEventListener('DOMContentLoaded', () => {
    const images = document.querySelectorAll('.image-slider img');
    if (images.length > 0) {
        let current = 0;
        setInterval(() => {
            images[current].classList.remove('active');
            current = (current + 1) % images.length;
            images[current].classList.add('active');
        }, 5000); // Switch every 5 seconds
    }
});
