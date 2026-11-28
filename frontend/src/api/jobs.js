import { api } from './client'

const BASE = '/api/employer/jobs'

export async function getMyJobs() {
  const res = await api.get(BASE)
  return res.data.data
}

export async function getMyJob(id) {
  const res = await api.get(`${BASE}/${id}`)
  return res.data.data
}

export async function createJob(form) {
  const res = await api.post(BASE, form)
  return res.data.data
}

export async function updateJob(id, form) {
  const res = await api.put(`${BASE}/${id}`, form)
  return res.data.data
}

export async function changeJobStatus(id, status) {
  const res = await api.patch(`${BASE}/${id}/status`, { status })
  return res.data.data
}

export async function deleteJob(id) {
  await api.delete(`${BASE}/${id}`)
}
