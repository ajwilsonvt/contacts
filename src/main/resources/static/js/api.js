/* Calls the REST API. Failures reject with the problem details the server sent. */
async function request(method, path, body) {
  let response;
  try {
    response = await fetch(`/api${path}`, {
      method,
      headers: body ? { 'Content-Type': 'application/json' } : {},
      body: body ? JSON.stringify(body) : undefined,
    });
  } catch {
    throw { detail: 'The server could not be reached.', fieldErrors: [] };
  }
  if (response.status === 204) {
    return null;
  }
  const data = await response.json().catch(() => ({ detail: 'The server sent an unreadable reply.' }));
  if (!response.ok) {
    throw { fieldErrors: [], ...data };
  }
  return data;
}

export const api = {
  list: (query) => request('GET', `/contacts?q=${encodeURIComponent(query)}`),
  get: (id) => request('GET', `/contacts/${id}`),
  save: (id, contact) => request(id ? 'PUT' : 'POST', id ? `/contacts/${id}` : '/contacts', contact),
  remove: (id) => request('DELETE', `/contacts/${id}`),
  duplicates: () => request('GET', '/duplicates'),
  dismiss: (firstId, secondId) => request('POST', '/duplicates/dismiss', { firstId, secondId }),
  merge: (keepId, removeId, contact) => request('POST', '/duplicates/merge', { keepId, removeId, contact }),
  graph: () => request('GET', '/graph'),
  setRule: (rule, enabled) => request('PUT', `/graph/rules/${rule}`, { enabled }),
  hideLink: (firstId, secondId, rule) => request('POST', '/graph/hidden', { firstId, secondId, rule }),
  showLink: (link) => request('DELETE', `/graph/hidden?${new URLSearchParams(link)}`),
};
