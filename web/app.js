// Punto de entrada: inicio y cierre de sesión, y conexión de los eventos.
import { api, setSessionExpiredHandler } from './api.js';
import { clearSession, getToken, saveToken, setUser } from './session.js';
import { openTicketForm, submitTicketForm } from './ticket-form.js';
import { clearTickets, refresh, render, switchView } from './ticket-list.js';
import { byId } from './ui.js';

const ROLE_NAMES = { admin: 'Administrador', technician: 'Técnico', requester: 'Solicitante' };
const DEMO_ACCOUNTS = {
  admin: ['admin@techdesk.test', 'DemoAdmin123'],
  technician: ['tecnico@techdesk.test', 'DemoTec123'],
  requester: ['docente@techdesk.test', 'DemoDoc123'],
};

function showLogin(message = '') {
  clearSession();
  for (const dialog of document.querySelectorAll('dialog[open]')) dialog.close();
  clearTickets();
  byId('workspace').hidden = true;
  byId('login').hidden = false;
  byId('login-error').textContent = message;
}

async function showWorkspace(user) {
  setUser(user);
  byId('login').hidden = true;
  byId('notice').hidden = true;
  byId('workspace').hidden = false;
  byId('user-name').textContent = user.name;
  byId('user-role').textContent = ROLE_NAMES[user.role];
  byId('avatar').textContent = user.name[0];
  byId('welcome').textContent = 'Hola, ' + user.name + '.';
  switchView('dashboard');
  await refresh();
}

async function logIn(event) {
  event.preventDefault();
  byId('login-error').textContent = '';
  try {
    const credentials = Object.fromEntries(new FormData(event.target));
    const result = await api('login', 'POST', credentials);
    saveToken(result.token);
    await showWorkspace(result.user);
  } catch (error) {
    byId('login-error').textContent = error.message;
  }
}

async function logOut() {
  try {
    await api('logout', 'POST');
  } catch {
    // Aunque el servidor no responda, la sesión se cierra en este navegador.
  }
  showLogin();
}

function fillDemoAccount(role) {
  const [email, password] = DEMO_ACCOUNTS[role];
  byId('login-form').elements.email.value = email;
  byId('login-form').elements.password.value = password;
}

setSessionExpiredHandler(() => showLogin('Tu sesión terminó. Inicia sesión de nuevo.'));

byId('login-form').addEventListener('submit', logIn);
byId('logout').addEventListener('click', logOut);
for (const button of document.querySelectorAll('[data-demo]')) {
  button.addEventListener('click', () => fillDemoAccount(button.dataset.demo));
}

byId('nav-dashboard').addEventListener('click', () => switchView('dashboard'));
byId('nav-tickets').addEventListener('click', () => switchView('tickets'));
byId('refresh').addEventListener('click', refresh);
byId('search').addEventListener('input', render);
byId('filter-status').addEventListener('change', render);
byId('filter-priority').addEventListener('change', render);

byId('new-ticket').addEventListener('click', openTicketForm);
byId('nav-new').addEventListener('click', openTicketForm);
byId('ticket-form').addEventListener('submit', submitTicketForm);
for (const button of document.querySelectorAll('[data-close]')) {
  button.addEventListener('click', () => byId(button.dataset.close).close());
}

// Si la pestaña ya tenía una sesión, se intenta recuperarla.
if (getToken()) {
  api('me').then(showWorkspace).catch(() => {
    if (getToken()) showLogin();
  });
}
