import { api } from '../api.js';
import { h } from '../dom.js';

const FIELDS = [['name', 'Name', 100], ['organization', 'Organization', 100], ['phone', 'Phone', 40],
  ['email', 'Email', 254], ['tags', 'Tags, separated by commas', 400], ['notes', 'Notes', 2000]];

export async function form({ params: [id] }) {
  const contact = id ? await api.get(id) : {};
  const inputs = {};
  const errors = {};
  const alert = h('p', { class: 'error', role: 'alert' });
  const rows = FIELDS.map(([field, label, max]) => {
    const value = field === 'tags' ? (contact.tags ?? []).join(', ') : contact[field] ?? '';
    inputs[field] = h(field === 'notes' ? 'textarea' : 'input', { name: field, maxlength: max });
    inputs[field].value = value;
    errors[field] = h('span', { class: 'error' });
    return h('label', { class: 'field' }, label, inputs[field], errors[field]);
  });

  async function save(event) {
    event.preventDefault();
    const body = Object.fromEntries(FIELDS.map(([field]) => [field, inputs[field].value]));
    body.tags = body.tags.split(',').map((tag) => tag.trim()).filter(Boolean);
    Object.values(errors).forEach((span) => (span.textContent = ''));
    try {
      await api.save(id, body);
      location.hash = '#/';
    } catch (problem) {
      alert.textContent = problem.detail;
      for (const { field, message } of problem.fieldErrors) {
        if (errors[field]) {
          errors[field].textContent = message;
        }
      }
    }
  }

  const remove = h('button', { type: 'button', class: 'danger', onclick: async () => {
    if (remove.dataset.armed) {
      try {
        await api.remove(id);
        location.hash = '#/';
      } catch (problem) {
        alert.textContent = problem.detail;
      }
    } else {
      remove.dataset.armed = 'yes';
      remove.textContent = 'Press again to delete';
    }
  } }, 'Delete');

  return [h('h1', {}, id ? 'Edit contact' : 'Add contact'), alert,
    h('form', { onsubmit: save, novalidate: true }, rows,
      h('div', { class: 'row' }, h('button', { type: 'submit', class: 'primary' }, 'Save'),
        id ? remove : null, h('a', { href: '#/' }, 'Cancel')))];
}
