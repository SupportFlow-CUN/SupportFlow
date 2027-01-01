// Detalle de una solicitud: datos, edición e historial.
import { api } from './api.js';
import { getUser } from './session.js';
import {
  badge, byId, element, field, formatDate, formatTicketCode, notice, select,
} from './ui.js';

const TRANSITIONS = {
  'Abierta': ['Abierta', 'En proceso', 'Cerrada'],
  'En proceso': ['En proceso', 'Abierta', 'Resuelta'],
  'Resuelta': ['Resuelta', 'En proceso', 'Cerrada'],
};
const PRIORITIES = ['Baja', 'Media', 'Alta', 'Crítica'];

export async function openTicket(id, onSaved) {
  try {
    const { ticket, history } = await api('tickets/' + id);
    const container = byId('detail-content');
    container.replaceChildren(...createSummary(ticket));
    if (canEdit(ticket)) {
      const technicians = await api('technicians');
      container.append(createEditForm(ticket, technicians, onSaved));
    }
    container.append(element('h3', 'Historial de actividad'), createHistory(history));
    if (!byId('detail').open) byId('detail').showModal();
  } catch (error) {
    notice(error.message, true);
  }
}

function canEdit(ticket) {
  const user = getUser();
  if (user.role === 'requester' || ticket.status === 'Cerrada') return false;
  return user.role === 'admin' ||
    ticket.technician_id === null ||
    ticket.technician_id === user.id;
}

function createSummary(ticket) {
  const head = element('div', undefined, 'dialog-head');
  const closeButton = element('button', '×', 'close');
  closeButton.setAttribute('aria-label', 'Cerrar');
  closeButton.addEventListener('click', () => byId('detail').close());
  head.append(element('h2', formatTicketCode(ticket.id) + ' · ' + ticket.title), closeButton);

  const badges = element('div');
  badges.append(badge(ticket.status), document.createTextNode(' '), badge(ticket.priority));

  const data = element('div', undefined, 'detail-data');
  for (const line of [
    'Solicitante: ' + ticket.requester_name,
    'Ubicación: ' + ticket.location,
    'Categoría: ' + ticket.category,
    'Técnico: ' + (ticket.technician_name || 'Sin asignar'),
    'Registro: ' + formatDate(ticket.created_at),
  ]) data.append(element('div', line));

  return [head, badges, element('p', ticket.description, 'detail-info'), data];
}

function createEditForm(ticket, technicians, onSaved) {
  const user = getUser();
  const form = element('form');

  const statusOptions = TRANSITIONS[ticket.status].map(value => [value, value]);
  const priorityOptions = PRIORITIES.map(value => [value, value]);
  const fields = element('div', undefined, 'fields');
  fields.append(
    field('Estado', select('status', statusOptions, ticket.status)),
    field('Prioridad', select('priority', priorityOptions, ticket.priority)));

  const technicianOptions = [
    ['', 'Sin asignar'],
    ...technicians
      .filter(technician => user.role === 'admin' || technician.id === user.id)
      .map(technician => [String(technician.id), technician.name]),
  ];

  const note = element('textarea');
  note.name = 'note';
  note.maxLength = 500;
  note.rows = 2;

  const errorMessage = element('p', '', 'error');
  const saveButton = element('button', 'Guardar cambios', 'primary');
  saveButton.type = 'submit';

  form.append(
    fields,
    field('Técnico asignado', select('technician_id', technicianOptions, ticket.technician_id)),
    field('Nota de seguimiento', note),
    errorMessage,
    saveButton);

  form.addEventListener('submit', async event => {
    event.preventDefault();
    try {
      const changes = Object.fromEntries(new FormData(form));
      changes.technician_id = changes.technician_id ? Number(changes.technician_id) : null;
      await api('tickets/' + ticket.id, 'PATCH', changes);
      byId('detail').close();
      notice('Solicitud actualizada.');
      await onSaved();
    } catch (error) {
      errorMessage.textContent = error.message;
    }
  });
  return form;
}

function createHistory(history) {
  const list = element('ul', undefined, 'history');
  for (const entry of history) {
    const item = element('li', entry.event);
    item.append(element('small', entry.actor_name + ' · ' + formatDate(entry.created_at)));
    list.append(item);
  }
  return list;
}
