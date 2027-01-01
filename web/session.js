// Sesión: token guardado en la pestaña y usuario actual.
const TOKEN_KEY = 'td_token';

let token = sessionStorage.getItem(TOKEN_KEY) || '';
let currentUser = null;

export const getToken = () => token;
export const getUser = () => currentUser;

export function saveToken(value) {
  token = value;
  sessionStorage.setItem(TOKEN_KEY, value);
}

export function setUser(user) {
  currentUser = user;
}

export function clearSession() {
  token = '';
  currentUser = null;
  sessionStorage.removeItem(TOKEN_KEY);
}
