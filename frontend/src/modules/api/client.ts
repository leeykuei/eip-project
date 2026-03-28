import axios, { type AxiosError } from 'axios';

const baseURL = import.meta.env.VITE_API_BASE_URL ?? 'http://localhost:8080/api/v1';

export const apiClient = axios.create({
  baseURL,
  timeout: 10000,
  headers: {
    'Content-Type': 'application/json',
  },
});

apiClient.interceptors.request.use((config) => {
  const token = localStorage.getItem('eip_access_token');
  if (token) {
    config.headers.Authorization = `Bearer ${token}`;
  }
  return config;
});

// T044: Scrub Authorization header from error logs to prevent token leakage
apiClient.interceptors.response.use(
  (response) => response,
  (error: AxiosError) => {
    if (error.config?.headers) {
      delete error.config.headers['Authorization'];
    }
    return Promise.reject(error);
  }
);
