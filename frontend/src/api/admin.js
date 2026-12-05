import { api } from './client'

const BASE = '/api/admin'

export async function getAdminStats() {
  const res = await api.get(`${BASE}/stats`)
  return res.data.data
}

export async function getAdminUsers() {
  const res = await api.get(`${BASE}/users`)
  return res.data.data
}

export async function setUserEnabled(id, enabled) {
  const res = await api.patch(`${BASE}/users/${id}/enabled`, { enabled })
  return res.data.data
}

export async function getAdminJobs() {
  const res = await api.get(`${BASE}/jobs`)
  return res.data.data
}

export async function closeJobAsAdmin(id) {
  const res = await api.patch(`${BASE}/jobs/${id}/close`)
  return res.data.data
}
