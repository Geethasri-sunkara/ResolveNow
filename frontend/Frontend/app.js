
const API = 'http://localhost:8080';

let token = sessionStorage.getItem('rn_token') || '';
let currentUsername = sessionStorage.getItem('rn_user') || '';
let currentUserId = sessionStorage.getItem('rn_userId') || '';
let currentUserRole = (sessionStorage.getItem('rn_role') || 'USER').toUpperCase();

let complaints = [];
let assignments = [];
let notifications = [];

const $ = id => document.getElementById(id);

const show = (el, yes = true) => {
  if (el) el.classList.toggle('hidden', !yes);
};

function message(id, text, error = false) {
  const el = $(id);
  if (!el) return;

  el.textContent = text;
  el.classList.toggle('error', error);
  show(el, true);
}

function toast(text) {
  const el = $('globalMessage');
  if (!el) return;

  el.textContent = text;
  show(el, true);

  setTimeout(() => show(el, false), 3500);
}

// API REQUEST FUNCTION

async function api(path, options = {}) {
  const headers = {
    'Content-Type': 'application/json',
    ...(options.headers || {})
  };

  if (token && !headers.Authorization) {
    headers.Authorization = `Bearer ${token}`;
  }

  const response = await fetch(API + path, {
    ...options,
    headers
  });

  const raw = await response.text();

  let data = null;

  try {
    data = raw ? JSON.parse(raw) : null;
  } catch {
    data = raw;
  }

  if (!response.ok) {
    const msg =
      (data && (data.error || data.message)) ||
      (typeof data === 'string' && data) ||
      `${response.status} ${response.statusText}`;

    throw new Error(msg);
  }

  return data;
}

// SHOW LOGIN OR DASHBOARD

function showDashboard() {
  show($('authPanel'), !token);
  show($('dashboard'), !!token);
  show($('logoutBtn'), !!token);

  if ($('userBadge')) {
    $('userBadge').textContent = token
      ? `Signed in: ${currentUsername || 'User'} (${currentUserRole})`
      : 'Not logged in';
  }
}

// LOGIN AND REGISTER TABS

document.querySelectorAll('[data-auth]').forEach(btn => {
  btn.addEventListener('click', () => {
    document.querySelectorAll('[data-auth]').forEach(b => {
      b.classList.toggle('active', b === btn);
    });

    show($('loginForm'), btn.dataset.auth === 'login');
    show($('registerForm'), btn.dataset.auth === 'register');
    show($('authMessage'), false);
  });
});

// LOGIN

$('loginForm').addEventListener('submit', async e => {
  e.preventDefault();

  try {
    const result = await api('/auth/login', {
      method: 'POST',
      headers: {},
      body: JSON.stringify({
        username: $('loginUsername').value.trim(),
        password: $('loginPassword').value
      })
    });

    if (!result.token || result.userId == null) {
      throw new Error(
        'Login response is missing token or user ID. Please check AuthController.'
      );
    }

    token = result.token;

    currentUsername =
      result.username || $('loginUsername').value.trim();

    currentUserId = String(result.userId);
    currentUserRole = String(result.role || 'USER').toUpperCase();

    sessionStorage.setItem('rn_token', token);
    sessionStorage.setItem('rn_user', currentUsername);
    sessionStorage.setItem('rn_userId', currentUserId);
    sessionStorage.setItem('rn_role', currentUserRole);

    showDashboard();

    await refreshAll();

    toast('Login successful. Welcome to ResolveNow!');

  } catch (err) {
    message(
      'authMessage',
      err.message + ' — check API Gateway and credentials.',
      true
    );
  }
});

// REGISTER

$('registerForm').addEventListener('submit', async e => {
  e.preventDefault();

  try {
    await api('/auth/register', {
      method: 'POST',
      headers: {},
      body: JSON.stringify({
        username: $('registerUsername').value.trim(),
        email: $('registerEmail').value.trim(),
        password: $('registerPassword').value,
        role: 'USER'
      })
    });

    message(
      'authMessage',
      'Account created successfully. Please switch to Login and sign in.'
    );

    $('registerForm').reset();

  } catch (err) {
    message('authMessage', err.message, true);
  }
});

// LOGOUT

$('logoutBtn').addEventListener('click', () => {
  token = '';
  currentUsername = '';
  currentUserId = '';
  currentUserRole = 'USER';

  sessionStorage.removeItem('rn_token');
  sessionStorage.removeItem('rn_user');
  sessionStorage.removeItem('rn_userId');
  sessionStorage.removeItem('rn_role');

  complaints = [];
  assignments = [];
  notifications = [];

  showDashboard();

  toast('Logged out.');
});

// CREATE COMPLAINT

$('complaintForm').addEventListener('submit', async e => {
  e.preventDefault();

  try {
    if (!currentUserId) {
      throw new Error('User ID not found. Please log in again.');
    }

    const description =
      $('complaintDescription').value.trim();

    const result = await api('/complaints', {
      method: 'POST',
      body: JSON.stringify({
        userId: Number(currentUserId),
        description: description,
        status: 'OPEN'
      })
    });

    $('complaintDescription').value = '';

    message(
      'complaintMessage',
      `Complaint submitted successfully. ID: ${result.complaintId}.`
    );

    await refreshAll();

  } catch (err) {
    message(
      'complaintMessage',
      err.message +
      ' — verify that Complaint, Assignment and Notification services are running.',
      true
    );
  }
});

// REFRESH BUTTON

$('refreshBtn').addEventListener('click', refreshAll);

// NOTIFICATIONS BUTTON

$('notificationsBtn').addEventListener('click', async () => {
  try {
    await refreshAll();
    renderNotifications(true);

  } catch (err) {
    toast('Could not load notifications: ' + err.message);
  }
});

// COMPLAINT SEARCH

$('searchComplaints').addEventListener(
  'input',
  renderComplaints
);

// COMPLAINT STATUS FILTER

const statusFilter = $('statusFilter');

if (statusFilter) {
  statusFilter.addEventListener(
    'change',
    renderComplaints
  );
}

// LOAD USER-SPECIFIC OR ADMIN DATA

async function refreshAll() {
  if (!token) return;

  if (!currentUserId) {
    toast('User ID not found. Please log out and log in again.');
    return;
  }

  try {
    const results = await Promise.allSettled([
      api('/complaints'),
      api('/assignments'),
      api('/notifications')
    ]);

    // ADMIN CAN VIEW ALL COMPLAINTS.
    // USER CAN VIEW ONLY THEIR OWN COMPLAINTS.

    let allComplaints = [];

    if (results[0].status === 'fulfilled') {
      allComplaints = Array.isArray(results[0].value)
        ? results[0].value
        : [];

      complaints = currentUserRole === 'ADMIN'
        ? allComplaints
        : allComplaints.filter(c =>
            Number(c.userId) === Number(currentUserId)
          );

    } else {
      complaints = [];
      toast('Complaints: ' + results[0].reason.message);
    }

    // ASSIGNMENTS

    const userComplaintIds = new Set(
      complaints.map(c => Number(c.complaintId))
    );

    if (results[1].status === 'fulfilled') {
      const allAssignments = Array.isArray(results[1].value)
        ? results[1].value
        : [];

      assignments = currentUserRole === 'ADMIN'
        ? allAssignments
        : allAssignments.filter(a =>
            userComplaintIds.has(Number(a.complaintId))
          );

    } else {
      assignments = [];
    }

    // NOTIFICATIONS

    if (results[2].status === 'fulfilled') {
      const allNotifications = Array.isArray(results[2].value)
        ? results[2].value
        : [];

      notifications = currentUserRole === 'ADMIN'
        ? allNotifications
        : allNotifications.filter(n =>
            Number(n.userId) === Number(currentUserId)
          );

    } else {
      notifications = [];
    }

    renderStats();
    renderComplaints();
    renderAssignments();
    renderNotifications(false);

  } catch (err) {
    toast(err.message);
  }
}

// DASHBOARD STATISTICS

function renderStats() {
  $('totalComplaints').textContent = complaints.length;

  $('activeComplaints').textContent =
    complaints.filter(c =>
      !['RESOLVED', 'CLOSED'].includes(
        String(c.status || '').toUpperCase()
      )
    ).length;

  $('resolvedComplaints').textContent =
    complaints.filter(c =>
      ['RESOLVED', 'CLOSED'].includes(
        String(c.status || '').toUpperCase()
      )
    ).length;

  $('notificationCount').textContent =
    notifications.length;
}

// STATUS BADGE

function badge(status) {
  const s = String(status || 'OPEN').toUpperCase();

  const cls = ['RESOLVED', 'CLOSED'].includes(s)
    ? 'resolved'
    : s === 'OPEN'
      ? 'open'
      : '';

  return `<span class="pill ${cls}">${escapeHtml(s)}</span>`;
}

// COMPLAINT TABLE WITH SEARCH AND STATUS FILTER

function renderComplaints() {
  const q = $('searchComplaints').value.toLowerCase();

  const selectedStatus = statusFilter
    ? statusFilter.value
    : 'ALL';

  const list = complaints.filter(c => {
    const matchesSearch =
      `${c.complaintId} ${c.description} ${c.status}`
        .toLowerCase()
        .includes(q);

    const matchesStatus =
      selectedStatus === 'ALL' ||
      String(c.status || '').toUpperCase() === selectedStatus;

    return matchesSearch && matchesStatus;
  });

  if (!list.length) {
    $('complaintsTable').innerHTML =
      '<tr><td colspan="5" class="empty">No matching complaints.</td></tr>';
    return;
  }

  $('complaintsTable').innerHTML = list.map(c => {
    const a = assignments.find(
      x => Number(x.complaintId) === Number(c.complaintId)
    );

    return `
      <tr>
        <td>#${escapeHtml(c.complaintId)}</td>

        <td>${escapeHtml(c.description || '')}</td>

        <td>${badge(c.status)}</td>

        <td>
          ${
            a
              ? `${escapeHtml(a.department || '—')}<br>
                 <small>${escapeHtml(a.assignedTo || '')}</small>`
              : 'Pending assignment'
          }
        </td>

        <td>
          <select
            class="action-select"
            aria-label="Update status"
            data-status-id="${escapeHtml(c.complaintId)}"
          >
            <option value="">Update status…</option>
            <option>OPEN</option>
            <option>IN_PROGRESS</option>
            <option>RESOLVED</option>
            <option>CLOSED</option>
          </select>
        </td>
      </tr>
    `;
  }).join('');

  // UPDATE COMPLAINT STATUS

  document.querySelectorAll('[data-status-id]').forEach(sel => {
    sel.addEventListener('change', async () => {
      if (!sel.value) return;

      const id = sel.dataset.statusId;
      const status = sel.value;

      try {
        await api(
          `/complaints/${encodeURIComponent(id)}/status?status=${encodeURIComponent(status)}`,
          { method: 'PUT' }
        );

        toast(`Complaint #${id} updated to ${status}.`);

        await refreshAll();

      } catch (err) {
        toast('Status update failed: ' + err.message);
        sel.value = '';
      }
    });
  });
}

// ASSIGNMENTS TABLE

function renderAssignments() {
  if (!assignments.length) {
    $('assignmentsTable').innerHTML =
      '<tr><td colspan="5" class="empty">No assignments available.</td></tr>';
    return;
  }

  $('assignmentsTable').innerHTML = assignments.map(a => `
    <tr>
      <td>#${escapeHtml(a.assignmentId)}</td>
      <td>#${escapeHtml(a.complaintId)}</td>
      <td>${escapeHtml(a.assignedTo || '—')}</td>
      <td>${escapeHtml(a.department || '—')}</td>
      <td>${badge(a.status)}</td>
    </tr>
  `).join('');
}

// NOTIFICATIONS

function renderNotifications(all) {
  const list = all
    ? notifications
    : notifications.slice(-5).reverse();

  if (!list.length) {
    $('notificationsList').innerHTML =
      '<div class="empty">No notifications available yet.</div>';

    renderStats();
    return;
  }

  $('notificationsList').innerHTML = list.map(n => `
    <div class="notification-item">
      <span class="notification-dot"></span>

      <div>
        <p>${escapeHtml(n.message || 'Notification')}</p>

        <small>
          Complaint #${escapeHtml(n.complaintId)}
          · ${escapeHtml(n.status || 'UNREAD')}
        </small>
      </div>
    </div>
  `).join('');

  renderStats();
}

// HTML SECURITY

function escapeHtml(value) {
  return String(value ?? '').replace(/[&<>"']/g, ch => ({
    '&': '&amp;',
    '<': '&lt;',
    '>': '&gt;',
    '"': '&quot;',
    "'": '&#39;'
  }[ch]));
}

// INITIALIZE APPLICATION

showDashboard();

if (token) {
  refreshAll();
}
