// Thin API client. In the demo profile the "session" is the X-Demo-User
// header standing in for a SAML assertion. In the saml profile the
// browser carries the real session cookie and no header is sent —
// delete the header logic and this file barely changes.
let currentUser = localStorage.getItem('demoUser') || null

export function setCurrentUser(userId) {
  currentUser = userId
  if (userId) localStorage.setItem('demoUser', userId)
  else localStorage.removeItem('demoUser')
}

export function getCurrentUser() {
  return currentUser
}

async function request(path, options = {}) {
  const headers = { 'Content-Type': 'application/json', ...(options.headers || {}) }
  if (currentUser) headers['X-Demo-User'] = currentUser
  const response = await fetch(path, { ...options, headers })
  const body = await response.json().catch(() => null)
  if (!response.ok) {
    const message = body?.message || body?.error || `HTTP ${response.status}`
    throw new Error(message)
  }
  return body
}

export const api = {
  demoUsers: () => request('/api/demo/users'),
  me: () => request('/api/me'),
  cases: () => request('/api/cases'),
  createCase: (branch, amount) =>
    request('/api/cases', { method: 'POST', body: JSON.stringify({ branch, amount }) }),
  caseAction: (id, action) =>
    request(`/api/cases/${id}/${action}`, { method: 'POST' }),
  decision: (id, permission) =>
    request(`/api/cases/${id}/decision?permission=${permission}`),
  audit: () => request('/api/audit'),
  roles: () => request('/api/admin/roles'),
  claims: () => request('/api/claims'),
}
