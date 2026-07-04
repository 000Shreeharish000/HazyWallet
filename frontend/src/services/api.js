const BASE_URL = ''; // Proxied via Vite config to http://localhost:8080

const getHeaders = () => {
  const token = localStorage.getItem('token');
  const headers = {
    'Content-Type': 'application/json',
  };
  if (token) {
    headers['Authorization'] = `Bearer ${token}`;
  }
  return headers;
};

const handleResponse = async (response) => {
  if (!response.ok) {
    const errorData = await response.json().catch(() => ({ message: 'Request failed' }));
    throw new Error(errorData.message || errorData.error || 'Server error occurred');
  }
  if (response.status === 204) {
    return null;
  }
  return response.json();
};

export const api = {
  // Authentication
  login: async (email, password) => {
    const response = await fetch(`${BASE_URL}/api/auth/login`, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ email, password }),
    });
    const data = await handleResponse(response);
    if (data.token) {
      localStorage.setItem('token', data.token);
      localStorage.setItem('user', JSON.stringify({
        id: data.userId,
        email: data.email,
        name: data.name,
        role: data.role
      }));
    }
    return data;
  },

  register: async (name, email, password, phone, role = 'USER') => {
    const response = await fetch(`${BASE_URL}/api/auth/register`, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ name, email, password, phone, role }),
    });
    return handleResponse(response);
  },

  logout: () => {
    localStorage.removeItem('token');
    localStorage.removeItem('user');
  },

  getCurrentUser: () => {
    const userStr = localStorage.getItem('user');
    return userStr ? JSON.parse(userStr) : null;
  },

  // Wallet
  getWallet: async () => {
    const response = await fetch(`${BASE_URL}/api/wallets/me`, {
      method: 'GET',
      headers: getHeaders(),
    });
    return handleResponse(response);
  },

  updateLimit: async (newLimit) => {
    const response = await fetch(`${BASE_URL}/api/wallets/me/limit`, {
      method: 'PUT',
      headers: getHeaders(),
      body: JSON.stringify({ limit: newLimit }),
    });
    return handleResponse(response);
  },

  deposit: async (amount) => {
    const response = await fetch(`${BASE_URL}/api/wallets/me/deposit`, {
      method: 'POST',
      headers: getHeaders(),
      body: JSON.stringify({ amount }),
    });
    return handleResponse(response);
  },

  // Transactions
  getHistory: async () => {
    const response = await fetch(`${BASE_URL}/api/transactions/history`, {
      method: 'GET',
      headers: getHeaders(),
    });
    return handleResponse(response);
  },

  createTransaction: async (requestData) => {
    const response = await fetch(`${BASE_URL}/api/transactions`, {
      method: 'POST',
      headers: getHeaders(),
      body: JSON.stringify(requestData),
    });
    return handleResponse(response);
  },

  // Merchants
  getMerchants: async () => {
    const response = await fetch(`${BASE_URL}/api/merchants`, {
      method: 'GET',
      headers: getHeaders(),
    });
    return handleResponse(response);
  },

  // AI Reports
  getAIReports: async () => {
    const response = await fetch(`${BASE_URL}/api/ai/reports`, {
      method: 'GET',
      headers: getHeaders(),
    });
    return handleResponse(response);
  },

  generateAIReport: async (type = 'WEEKLY') => {
    const response = await fetch(`${BASE_URL}/api/ai/report`, {
      method: 'POST',
      headers: getHeaders(),
      body: JSON.stringify({ type }),
    });
    return handleResponse(response);
  },

  // Notifications
  getNotifications: async () => {
    const response = await fetch(`${BASE_URL}/api/notifications`, {
      method: 'GET',
      headers: getHeaders(),
    });
    return handleResponse(response);
  },

  markNotificationRead: async (id) => {
    const response = await fetch(`${BASE_URL}/api/notifications/${id}/read`, {
      method: 'PUT',
      headers: getHeaders(),
    });
    return handleResponse(response);
  },

  markAllNotificationsRead: async () => {
    const response = await fetch(`${BASE_URL}/api/notifications/read-all`, {
      method: 'PUT',
      headers: getHeaders(),
    });
    return handleResponse(response);
  }
};
