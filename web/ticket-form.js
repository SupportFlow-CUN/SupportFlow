// Formulario para registrar una solicitud nueva.
import { api } from './api.js';
import { refresh } from './ticket-list.js';
import { byId, formatTicketCode, notice } from './ui.js';

export function openTicketForm() {
  byId('ticket-form').reset();
  byId('create-error').textContent = '';
  byId('editor').showModal();
}

export async function submitTicketForm(event) {
  event.preventDefault();
  try {
    const data = Object.fromEntries(new FormData(event.target));
    const ticket = await api('tickets', 'POST', data);
    byId('editor').close();
    notice('Solicitud ' + formatTicketCode(ticket.id) + ' registrada correctamente.');
    await refresh();
  } catch (error) {
    byId('create-error').textContent = error.message;
  }
}
