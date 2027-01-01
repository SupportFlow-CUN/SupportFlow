// Listado de solicitudes: carga, indicadores, filtros y tabla.
import { api } from './api.js';
import { openTicket } from './ticket-detail.js';
import { badge, byId, element, formatTicketCode, notice } from './ui.js';

let tickets = [];
let view = 'dashboard';

export async function refresh() {
  try {
    tickets = await api('tickets');
    render();
  } catch (error) {
    notice(error.message, true);
  }
}

// Borra los datos en pantalla para que no queden visibles al salir.
export function clearTickets() {
  tickets = [];
  render();
}

export function switchView(nextView) {
  view = nextView;
  const isDashboard = view === 'dashboard';
  byId('page-title').textContent = isDashboard ? 'Resumen' : 'Solicitudes';
  byId('list-title').textContent = isDashboard ? 'Solicitudes recientes' : 'Todas las solicitudes';
  byId('metrics').hidden = !isDashboard;
  byId('nav-dashboard').classList.toggle('active', isDashboard);
  byId('nav-tickets').classList.toggle('active', view === 'tickets');
  render();
}

export function render() {
  renderMetrics();
  renderTable();
}

function renderMetrics() {
  const countByStatus = (...statuses) =>
    tickets.filter(ticket => statuses.includes(ticket.status)).length;
  const metrics = [
    ['Total de solicitudes', tickets.length, '#176d68'],
    ['Abiertas', countByStatus('Abierta'), '#5588cf'],
    ['En proceso', countByStatus('En proceso'), '#d1a229'],
    ['Resueltas y cerradas', countByStatus('Resuelta', 'Cerrada'), '#40a47a'],
  ];

  byId('metrics').replaceChildren();
  for (const [label, count, color] of metrics) {
    const card = element('div', undefined, 'metric');
    const title = element('p');
    const indicator = element('span', undefined, 'indicator');
    indicator.style.background = color;
    title.append(indicator, document.createTextNode(label));
    card.append(title, element('div', count, 'count'));
    byId('metrics').append(card);
  }
}

function filterTickets() {
  const query = byId('search').value.toLowerCase().trim();
  const status = byId('filter-status').value;
  const priority = byId('filter-priority').value;
  const matchesQuery = ticket =>
    [ticket.title, ticket.location, ticket.category, String(ticket.id)]
      .join(' ').toLowerCase().includes(query);

  return tickets.filter(ticket =>
    (!query || matchesQuery(ticket)) &&
    (!status || ticket.status === status) &&
    (!priority || ticket.priority === priority));
}

function renderTable() {
  const filtered = filterTickets();
  const visible = view === 'dashboard' ? filtered.slice(0, 8) : filtered;

  byId('ticket-rows').replaceChildren();
  byId('empty').hidden = filtered.length > 0;
  for (const ticket of visible) byId('ticket-rows').append(createRow(ticket));
}

function createRow(ticket) {
  const row = element('tr');
  const addCell = (...content) => {
    const cell = element('td');
    cell.append(...content);
    row.append(cell);
  };
  const detailButton = element('button', 'Ver detalle', 'link-button');
  detailButton.addEventListener('click', () => openTicket(ticket.id, refresh));

  addCell(
    element('strong', ticket.title),
    element('small', formatTicketCode(ticket.id) + ' · ' + ticket.requester_name));
  addCell(element('strong', ticket.category), element('small', ticket.location));
  addCell(badge(ticket.priority));
  addCell(badge(ticket.status));
  addCell(ticket.technician_name || 'Sin asignar');
  addCell(detailButton);
  return row;
}
