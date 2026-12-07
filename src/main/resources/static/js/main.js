import { h } from './dom.js';
import { duplicates, merge } from './views/duplicates.js';
import { form } from './views/form.js';
import { graph } from './views/graph.js';
import { list } from './views/list.js';

const ROUTES = [
  [/^#\/$/, list],
  [/^#\/new$/, form],
  [/^#\/contacts\/(\d+)$/, form],
  [/^#\/duplicates$/, duplicates],
  [/^#\/merge\/(\d+)\/(\d+)$/, merge],
  [/^#\/graph$/, graph],
];

const view = document.getElementById('view');
let ticket = 0;

async function render() {
  const current = ++ticket;
  const hash = location.hash || '#/';
  const [pattern, page] = ROUTES.find(([candidate]) => candidate.test(hash)) ?? ROUTES[0];
  for (const link of document.querySelectorAll('nav a')) {
    link.toggleAttribute('aria-current', false);
    if (link.getAttribute('href') === hash) {
      link.setAttribute('aria-current', 'page');
    }
  }
  view.replaceChildren(h('p', {}, 'Loading…'));
  let content;
  try {
    content = await page({ params: pattern.exec(hash)?.slice(1) ?? [], reload: render });
  } catch (problem) {
    content = [h('p', { class: 'error', role: 'alert' }, problem.detail ?? 'Something went wrong.'),
      h('button', { type: 'button', onclick: render }, 'Try again')];
  }
  if (current === ticket) {
    view.replaceChildren(...[content].flat());
  }
}

const themes = ['system', 'light', 'dark'];
const toggle = document.getElementById('theme');
function applyTheme(theme) {
  document.documentElement.dataset.theme = theme;
  toggle.textContent = `Theme: ${theme}`;
  localStorage.setItem('theme', theme);
}
toggle.addEventListener('click', () =>
  applyTheme(themes[(themes.indexOf(document.documentElement.dataset.theme) + 1) % themes.length]));
applyTheme(localStorage.getItem('theme') ?? 'system');

addEventListener('hashchange', () => render().then(() => view.focus()));
render();
