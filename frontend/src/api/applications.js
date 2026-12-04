import { api } from './client'

// ---- Aday ----

// Başvuru formu için açık ilan bilgisi; kapalı ya da olmayan ilan 404 döner
export async function getJobForApply(jobId) {
  const res = await api.get(`/api/candidate/jobs/${jobId}`)
  return res.data.data
}

export async function applyToJob(jobId, coverLetter) {
  const res = await api.post('/api/candidate/applications', { jobId: Number(jobId), coverLetter })
  return res.data.data
}

export async function getMyApplications() {
  const res = await api.get('/api/candidate/applications')
  return res.data.data
}

export async function getMyApplication(id) {
  const res = await api.get(`/api/candidate/applications/${id}`)
  return res.data.data
}

// ---- İşveren ----

export async function getJobApplications(jobId) {
  const res = await api.get(`/api/employer/jobs/${jobId}/applications`)
  return res.data.data
}

export async function getEmployerApplication(id) {
  const res = await api.get(`/api/employer/applications/${id}`)
  return res.data.data
}

export async function changeApplicationStatus(id, status) {
  const res = await api.patch(`/api/employer/applications/${id}/status`, { status })
  return res.data.data
}
