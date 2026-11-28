import { api } from './client'

// Profil henüz yoksa backend 404 döner; bu durumda null verilir
export async function getMyCompany() {
  try {
    const res = await api.get('/api/employer/company')
    return res.data.data
  } catch (err) {
    if (err.response?.status === 404) {
      return null
    }
    throw err
  }
}

export async function saveMyCompany(form) {
  const res = await api.put('/api/employer/company', form)
  return res.data.data
}
