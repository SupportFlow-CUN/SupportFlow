// Funciones de interfaz que usan varios módulos.
export const byId = id => document.getElementById(id);

export function element(tag, text, className) {
  const node = document.createElement(tag);
  if (text !== undefined) node.textContent = text;
  if (className) node.className = className;
  return node;
}

export const badge = value =>
  element('span', value, 'badge ' + value.toLowerCase().replace(/ /g, '-'));

export function field(label, control) {
  const wrapper = element('label', label);
  wrapper.append(control);
  return wrapper;
}

export function select(name, options, current) {
  const list = element('select');
  list.name = name;
  for (const [value, label] of options) {
    const option = element('option', label);
    option.value = value;
    list.append(option);
  }
  list.value = String(current ?? '');
  return list;
}

export function notice(message, failed = false) {
  const box = byId('notice');
  box.hidden = false;
  box.textContent = message;
  box.className = failed ? 'failed' : '';
  setTimeout(() => { box.hidden = true; }, 4500);
}

export const formatTicketCode = id => 'TD-' + String(id).padStart(4, '0');

export const formatDate = value =>
  new Date(value.replace(' ', 'T') + 'Z')
    .toLocaleString('es-CO', { dateStyle: 'short', timeStyle: 'short' });
