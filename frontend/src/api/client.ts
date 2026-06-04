import axios, { InternalAxiosRequestConfig } from 'axios';

const appProfile = import.meta.env.VITE_APP_PROFILE || 'local';
const defaultApiBaseUrl = appProfile === 'prod'
  ? 'https://api.medicover360.example.com/api'
  : appProfile === 'dev'
    ? 'https://dev-api.medicover360.example.com/api'
    : 'http://localhost:8080/api';

export const apiClient = axios.create({
  baseURL: import.meta.env.VITE_API_URL || defaultApiBaseUrl
});

apiClient.interceptors.request.use((config: InternalAxiosRequestConfig) => {
  const token = localStorage.getItem('accessToken');
  const tenantId = localStorage.getItem('companyId');
  if (token) {
    config.headers.Authorization = `Bearer ${token}`;
  }
  if (tenantId) {
    config.headers['X-Tenant-Id'] = tenantId;
  }
  return config;
});

