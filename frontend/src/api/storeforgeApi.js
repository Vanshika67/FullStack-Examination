import axios from 'axios';
import { normalizeModulesResponse } from '../constants/modulesCatalog.js';

export const API_BASE_URL =
  import.meta.env?.VITE_API_BASE_URL || 'http://localhost:8080';

const apiClient = axios.create({
  baseURL: API_BASE_URL,
  timeout: 15000,
  headers: {
    'Content-Type': 'application/json',
  },
});

export function normalizeBuildResponse(rawData) {
  const data = rawData?.build ?? rawData?.data ?? rawData;
  if (!data || typeof data !== 'object') {
    return null;
  }

  const rawModules = data.selectedModules ?? data.modules;
  return {
    id: data.id ?? data.buildId,
    projectName: data.projectName ?? data.name ?? undefined,
    selectedModules: Array.isArray(rawModules)
      ? rawModules.map((m) => String(typeof m === 'string' ? m : m.id ?? m.code ?? m.name).toUpperCase())
      : undefined,
    status: String(data.status ?? data.buildStatus ?? 'CREATED').toUpperCase(),
    createdAt: data.createdAt ?? data.createdDate ?? data.timestamp ?? new Date().toISOString(),
  };
}

export async function getApiErrorMessage(error) {
  if (!error) {
    return 'An unexpected error occurred.';
  }

  if (!error.response) {
    if (error.code === 'ECONNABORTED') {
      return `Request timed out while contacting the StoreForge backend at ${API_BASE_URL}.`;
    }
    return `Backend service is temporarily unavailable at ${API_BASE_URL}. Please ensure the Spring Boot server is running and CORS is enabled.`;
  }

  const { status, data } = error.response;

  if (data instanceof Blob) {
    try {
      const text = await data.text();
      const parsed = JSON.parse(text);
      if (parsed?.message || parsed?.error) {
        return parsed.message || parsed.error;
      }
      if (text) return text;
    } catch {
      // Fallback to HTTP status message
    }
  }

  if (typeof data === 'string' && data.trim()) {
    return data;
  }

  if (data && typeof data === 'object') {
    if (data.message) return data.message;
    if (data.error) return `${data.error} (HTTP ${status})`;
  }

  return `Server returned an error (HTTP ${status}).`;
}

export async function fetchModules() {
  const response = await apiClient.get('/api/modules');
  return normalizeModulesResponse(response.data);
}

export async function createBuild({ projectName, selectedModules }) {
  const payload = {
    projectName: projectName.trim(),
    selectedModules,
  };
  const response = await apiClient.post('/api/builds', payload);
  return normalizeBuildResponse(response.data);
}

export async function getBuildById(id) {
  const response = await apiClient.get(`/api/builds/${encodeURIComponent(id)}`);
  return normalizeBuildResponse(response.data);
}

export async function generateBuild(id) {
  const response = await apiClient.post(`/api/builds/${encodeURIComponent(id)}/generate`);
  return normalizeBuildResponse(response.data);
}

function parseFilenameFromDisposition(disposition) {
  if (!disposition) return null;
  const utf8Match = disposition.match(/filename\*=UTF-8''([^;]+)/i);
  if (utf8Match?.[1]) {
    return decodeURIComponent(utf8Match[1]);
  }
  const basicMatch = disposition.match(/filename="?([^";]+)"?/i);
  return basicMatch?.[1] || null;
}

export async function downloadBuildZip(id, projectName) {
  const response = await apiClient.get(`/api/builds/${encodeURIComponent(id)}/zip`, {
    responseType: 'blob',
  });

  const disposition = response.headers?.['content-disposition'];
  const sanitizedName = (projectName || `storeforge-build-${id}`)
    .trim()
    .replace(/[^a-zA-Z0-9_-]+/g, '-');
  const filename = parseFilenameFromDisposition(disposition) || `${sanitizedName}.zip`;

  const blob = new Blob([response.data], { type: 'application/zip' });
  const downloadUrl = window.URL.createObjectURL(blob);
  const link = document.createElement('a');
  link.href = downloadUrl;
  link.setAttribute('download', filename);
  document.body.appendChild(link);
  link.click();
  link.remove();
  window.URL.revokeObjectURL(downloadUrl);

  return filename;
}

export default apiClient;
