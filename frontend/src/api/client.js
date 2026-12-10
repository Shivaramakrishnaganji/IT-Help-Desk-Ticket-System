const TOKEN_KEY = 'helpdesk_token';

export function getToken() {
  return localStorage.getItem(TOKEN_KEY);
}

export function setToken(token) {
  if (token) {
    localStorage.setItem(TOKEN_KEY, token);
  } else {
    localStorage.removeItem(TOKEN_KEY);
  }
}

async function request(path, options = {}) {
  const token = getToken();
  const headers = {
    'Content-Type': 'application/json',
    ...(token ? { Authorization: `Bearer ${token}` } : {}),
    ...options.headers,
  };

  const response = await fetch(path, { ...options, headers });

  if (response.status === 204) {
    return null;
  }

  const data = await response.json().catch(() => null);
  if (!response.ok) {
    let message = data?.message || `Request failed (${response.status})`;
    if (data?.fieldErrors) {
      const details = Object.entries(data.fieldErrors)
        .map(([field, msg]) => `${field}: ${msg}`)
        .join('; ');
      if (details) {
        message = `${message} — ${details}`;
      }
    }
    throw new Error(message);
  }

  return data;
}

export const api = {
  login: (userCode, password) =>
    request('/api/auth/login', {
      method: 'POST',
      body: JSON.stringify({ userCode, password }),
    }),

  registerEmployee: (payload) =>
    request('/api/auth/register', {
      method: 'POST',
      body: JSON.stringify(payload),
    }),

  getCurrentUser: () => request('/api/auth/me'),

  createTicket: (payload) =>
    request('/api/tickets', {
      method: 'POST',
      body: JSON.stringify(payload),
    }),

  getMyTickets: (status) => {
    const query = status ? `?status=${encodeURIComponent(status)}` : '';
    return request(`/api/tickets/my${query}`);
  },

  deleteTicket: (id) =>
    request(`/api/tickets/${id}`, {
      method: 'DELETE',
    }),

  getAllTickets: (status) => {
    const query = status ? `?status=${encodeURIComponent(status)}` : '';
    return request(`/api/tickets${query}`);
  },

  getTicketSummary: () => request('/api/tickets/summary'),

  resolveTicket: (id, resolutionNotes) =>
    request(`/api/tickets/${id}/resolve`, {
      method: 'PATCH',
      body: JSON.stringify({ resolutionNotes }),
    }),

  updateTicketStatus: (id, status, resolutionNotes = '') =>
    request(`/api/tickets/${id}/status`, {
      method: 'PATCH',
      body: JSON.stringify({ status, resolutionNotes }),
    }),
};
