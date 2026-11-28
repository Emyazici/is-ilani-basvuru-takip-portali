import { api } from './client'

export async function loginRequest(email, password) {
  const res = await api.post('/api/auth/login', { email, password })
  return res.data.data
}

export async function registerRequest(form) {
  const res = await api.post('/api/auth/register', form)
  return res.data.data
}

export async function logoutRequest() {
  await api.post('/api/auth/logout')
}
