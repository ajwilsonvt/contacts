import { api } from '../api.js';
import { h, s } from '../dom.js';

function drawing({ nodes, links, width, height }) {
  const at = new Map(nodes.map((node) => [node.id, node]));
  const pairs = new Map(links.map((link) => [`${link.firstId}-${link.secondId}`, link]));
  // Scrolls sideways on narrow screens so names stay legible instead of shrinking.
  return h('div', { class: 'diagram', tabindex: 0, role: 'region', 'aria-label': 'Connections diagram' },
    s('svg', { viewBox: `0 0 ${width} ${height}`, role: 'img',
      'aria-label': 'Diagram of connected contacts. The same connections are listed below.' },
    [...pairs.values()].map((link) => {
      const a = at.get(link.firstId);
      const b = at.get(link.secondId);
      return s('line', { x1: a.x, y1: a.y, x2: b.x, y2: b.y });
    }),
    nodes.map((node) => s('g', {}, s('circle', { cx: node.x, cy: node.y, r: 10 }),
      s('text', { x: node.x, y: node.y - 18 }, node.name)))));
}

export async function graph({ reload }) {
  const data = await api.graph();
  const name = new Map(data.nodes.map((node) => [node.id, node.name]));
  const label = new Map(data.rules.map((rule) => [rule.id, rule.label]));

  const rules = h('fieldset', { class: 'rules' }, h('legend', {}, 'Connect contacts by'), data.rules.map((rule) =>
    h('label', {}, h('input', { type: 'checkbox', checked: rule.enabled,
      onchange: (event) => api.setRule(rule.id, event.target.checked).then(reload) }), ` ${rule.label} `)));

  const connected = data.nodes.map((node) => {
    const own = data.links.filter((link) => link.firstId === node.id || link.secondId === node.id);
    if (!own.length) {
      return null;
    }
    return h('li', { class: 'card' }, h('h2', {}, h('a', { href: `#/contacts/${node.id}` }, node.name)),
      h('ul', {}, own.map((link) => {
        const other = name.get(link.firstId === node.id ? link.secondId : link.firstId);
        return h('li', {}, `${other}, connected through ${label.get(link.rule).toLowerCase()}: ${link.detail} `,
          h('button', { type: 'button', 'aria-label': `Hide link between ${node.name} and ${other}`,
            onclick: () => api.hideLink(link.firstId, link.secondId, link.rule).then(reload) }, 'Hide'));
      })));
  }).filter(Boolean);

  const hidden = data.hidden.map((link) => h('li', {},
    `${name.get(link.firstId)} and ${name.get(link.secondId)} (${label.get(link.rule).toLowerCase()}) `,
    h('button', { type: 'button', onclick: () => api.showLink(link).then(reload) }, 'Show again')));

  return [h('h1', {}, 'Connections'), rules, drawing(data),
    h('h2', {}, 'As a list'),
    connected.length ? h('ul', { class: 'cards' }, connected) : h('p', {}, 'No connections under these rules.'),
    hidden.length ? [h('h2', {}, 'Hidden links'), h('ul', {}, hidden)] : []].flat();
}
