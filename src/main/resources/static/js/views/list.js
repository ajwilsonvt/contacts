import { api } from '../api.js';
import { h } from '../dom.js';

const card = (c) => h('li', { class: 'card' },
  h('h2', {}, h('a', { href: `#/contacts/${c.id}` }, c.name)),
  h('div', { class: 'muted' }, [c.organization, c.phone, c.email].filter(Boolean).join(' · ')),
  h('div', {}, (c.tags ?? []).join(', ')));

export async function list() {
  const results = h('ul', { class: 'cards' });
  let latest = 0;
  const show = async (query) => {
    const ticket = ++latest;
    const contacts = await api.list(query);
    if (ticket === latest) {
      results.replaceChildren(...(contacts.length ? contacts.map(card)
        : [h('li', {}, query ? 'No contacts match.' : 'No contacts yet.')]));
    }
  };
  await show('');
  const search = h('input', { type: 'search', 'aria-label': 'Search contacts', placeholder: 'Search',
    oninput: (event) => show(event.target.value).catch((problem) => results.replaceChildren(h('li', {}, problem.detail))) });
  return [h('h1', {}, 'Contacts'), search, results];
}
