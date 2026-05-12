import axios from 'axios';

const api = axios.create({
  baseURL: 'http://localhost:9000',
  headers: { 'Content-Type': 'application/json' },
  withCredentials: false
});

// Injecte le token JWT dans chaque requête
api.interceptors.request.use(
  config => {
    const token = localStorage.getItem('academia_token');
    if (token) {
      config.headers.Authorization = `Bearer ${token}`;
    }
    return config;
  },
  error => Promise.reject(error)
);

// Gère les erreurs globalement
api.interceptors.response.use(
  response => response,
  error => {
    if (error.response?.status === 401) {
      localStorage.removeItem('academia_token');
      localStorage.removeItem('academia_user');
      if (window.location.pathname !== '/login') {
        window.location.href = '/login';
      }
    }
    return Promise.reject(error);
  }
);

export default api;