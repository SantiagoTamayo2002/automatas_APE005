// utils/api.js — Comunicación con el backend Spring Boot
const BASE = 'http://localhost:8081/api/automata';

async function request(path, options = {}) {
  const res = await fetch(`${BASE}${path}`, {
    headers: { 'Content-Type': 'application/json', ...options.headers },
    ...options,
  });
  if (!res.ok) {
    const err = await res.text();
    throw new Error(`API ${res.status}: ${err}`);
  }
  return res.json();
}

export const api = {
  getPreconfigured: ()         => request('/preconfigured'),
  getTestStrings: (id)         => request(`/test-strings/${id}`),
  convert: (nfa)               => request('/convert', { method: 'POST', body: JSON.stringify(nfa) }),
  minimize: (afd)              => request('/minimize', { method: 'POST', body: JSON.stringify(afd) }),
  simulateAll: (body)          => request('/simulate/all', { method: 'POST', body: JSON.stringify(body) }),
  verify: (body)               => request('/verify', { method: 'POST', body: JSON.stringify(body) }),
  health: ()                   => request('/health'),
};
