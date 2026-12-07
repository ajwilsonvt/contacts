import { api } from '../api.js';
import { h } from '../dom.js';

export async function duplicates({ reload }) {
  const suggestions = await api.duplicates();
  const items = suggestions.map(({ first, second, score, reasons }) => h('li', { class: 'card' },
    h('h2', {}, `${first.name} and ${second.name}`),
    h('p', {}, `Likelihood ${Math.round(score * 100)}%`),
    h('ul', {}, reasons.map((reason) => h('li', {}, `${reason.label}: ${reason.detail}`))),
    h('div', { class: 'row' },
      h('a', { class: 'button primary', href: `#/merge/${first.id}/${second.id}` }, 'Merge…'),
      h('button', { type: 'button', onclick: () => api.dismiss(first.id, second.id).then(reload) }, 'Keep both'))));
  return [h('h1', {}, 'Likely duplicates'),
    items.length ? h('ul', { class: 'cards' }, items) : h('p', {}, 'No likely duplicates.')];
}

const CHOICES = [['name', 'Name'], ['organization', 'Organization'], ['phone', 'Phone'],
  ['email', 'Email'], ['notes', 'Notes']];

/** Field-by-field chooser. The first contact is kept; tags are combined. */
export async function merge({ params: [keepId, removeId] }) {
  const [keep, remove] = await Promise.all([api.get(keepId), api.get(removeId)]);
  const alert = h('p', { class: 'error', role: 'alert' });
  const groups = CHOICES.map(([field, label]) => {
    const preferred = keep[field] ? keep : remove;
    return h('fieldset', {}, h('legend', {}, label), [keep, remove].map((contact, index) =>
      h('label', {}, h('input', { type: 'radio', name: field, value: index, checked: contact === preferred }),
        ` ${contact[field] ?? '(empty)'} `, h('br'))));
  });

  async function submit(event) {
    event.preventDefault();
    const chosen = new FormData(event.target);
    const merged = Object.fromEntries(CHOICES.map(([field]) =>
      [field, [keep, remove][Number(chosen.get(field))][field] ?? '']));
    merged.tags = [...new Set([...(keep.tags ?? []), ...(remove.tags ?? [])])];
    try {
      await api.merge(keep.id, remove.id, merged);
      location.hash = '#/duplicates';
    } catch (problem) {
      alert.textContent = [problem.detail, ...problem.fieldErrors.map((e) => `${e.field} ${e.message}`)].join(' ');
    }
  }

  return [h('h1', {}, 'Merge contacts'), h('p', {}, `${remove.name} will be deleted after merging.`), alert,
    h('form', { onsubmit: submit }, groups, h('div', { class: 'row' },
      h('button', { type: 'submit', class: 'primary' }, 'Merge'), h('a', { href: '#/duplicates' }, 'Cancel')))];
}
