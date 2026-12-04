import { api } from './client'

const BASE = '/api/candidate/resume'

// Özgeçmiş henüz yoksa backend 404 döner; bu durumda null verilir
export async function getMyResume() {
  try {
    const res = await api.get(BASE)
    return res.data.data
  } catch (err) {
    if (err.response?.status === 404) {
      return null
    }
    throw err
  }
}

export async function saveMyResume(form) {
  const res = await api.put(BASE, form)
  return res.data.data
}

export async function getMyExperience(id) {
  const res = await api.get(`${BASE}/experiences/${id}`)
  return res.data.data
}

export async function createExperience(form) {
  const res = await api.post(`${BASE}/experiences`, form)
  return res.data.data
}

export async function updateExperience(id, form) {
  const res = await api.put(`${BASE}/experiences/${id}`, form)
  return res.data.data
}

export async function deleteExperience(id) {
  await api.delete(`${BASE}/experiences/${id}`)
}
