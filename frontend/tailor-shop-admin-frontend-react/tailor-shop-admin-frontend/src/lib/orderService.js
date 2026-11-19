import api, { unwrap } from "./api";

const BASE_URL = "/api/v1/orders";

export async function getOrders(params = {}) {
  const response = await api.get(BASE_URL, { params });
  return unwrap(response.data);
}

export async function getOrderById(id) {
  const response = await api.get(`${BASE_URL}/${id}`);
  return unwrap(response.data);
}

export async function createOrder(payload) {
  const response = await api.post(BASE_URL, payload);
  return unwrap(response.data);
}

export async function updateOrder(id, payload) {
  const response = await api.put(`${BASE_URL}/${id}`, payload);
  return unwrap(response.data);
}

// ADMIN / MANAGER only
export async function deleteOrder(id) {
  const response = await api.delete(`${BASE_URL}/${id}`);
  return unwrap(response.data);
}

export async function assignTailor(id, tailorId) {
  const response = await api.patch(`${BASE_URL}/${id}/assign-tailor`, null, {
    params: { tailorId },
  });
  return unwrap(response.data);
}

export async function changeOrderStatus(id, payload) {
  const response = await api.patch(`${BASE_URL}/${id}/status`, payload);
  return unwrap(response.data);
}

export async function addPayment(id, amount) {
  const response = await api.post(
    `${BASE_URL}/${id}/payment`,
    JSON.stringify(Number(amount)),
  );
  return unwrap(response.data);
}
