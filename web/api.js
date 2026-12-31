// Comunicación con la API.
import { getToken } from './session.js';

let onSessionExpired = () => {};

export function setSessionExpiredHandler(handler) {
  onSessionExpired = handler;
}

export async function api(path, method = 'GET', data) {
  const headers = {};
  if (getToken()) headers.Authorization = 'Bearer ' + getToken();
  if (data) headers['Content-Type'] = 'application/json';

  const response = await fetch('/api/' + path, {
    method,
    headers,
    body: data ? JSON.stringify(data) : undefined,
  });
  const json = await response.json();

  // Un 401 fuera del inicio de sesión significa que la sesión ya no es válida.
  if (response.status === 401 && path !== 'login') onSessionExpired();
  if (!response.ok) throw new Error(json.error || 'No fue posible completar la operación.');
  return json;
}
