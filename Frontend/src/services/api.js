// All requests go through the API Gateway only — never straight to a microservice.
const GATEWAY = 'http://localhost:8080'

async function request(path, options = {}) {
  const res = await fetch(`${GATEWAY}${path}`, {
    headers: { 'Content-Type': 'application/json' },
    ...options,
  })
  const text = await res.text()
  const data = text ? JSON.parse(text) : null
  if (!res.ok) {
    const message = data?.message || data?.error || `Request failed (${res.status})`
    throw new Error(message)
  }
  return data
}

// ---------------------------------------------------------------------------
// Users
// ---------------------------------------------------------------------------
export const UsersAPI = {
  list: () => request('/users'),
  create: (payload) =>
    request('/users', { method: 'POST', body: JSON.stringify(payload) }),
  get: (id) => request(`/users/${id}`),
}

// ---------------------------------------------------------------------------
// Inventory
// ---------------------------------------------------------------------------
export const InventoryAPI = {
  list: () => request('/inventory'),
  add: (payload) =>
    request('/inventory', { method: 'POST', body: JSON.stringify(payload) }),
  get: (productId) => request(`/inventory/${productId}`),
  update: (productId, payload) =>
    request(`/inventory/${productId}`, { method: 'PUT', body: JSON.stringify(payload) }),
}

// ---------------------------------------------------------------------------
// Orders
// ---------------------------------------------------------------------------
export const OrdersAPI = {
  list: () => request('/orders'),
  create: (payload) =>
    request('/orders', { method: 'POST', body: JSON.stringify(payload) }),
  get: (orderId) => request(`/orders/${orderId}`),
}

export const GATEWAY_URL = GATEWAY
