import axios from 'axios'

// Ortak axios örneği; withCredentials refresh cookie'sinin gönderilmesi için gerekli
export const api = axios.create({
  baseURL: import.meta.env.VITE_API_URL,
  withCredentials: true,
})

// Access token yalnız bellekte tutulur (localStorage XSS'e açık)
let accessToken = null

export function setAccessToken(token) {
  accessToken = token
}

export function getAccessToken() {
  return accessToken
}

// Aynı anda gelen çağrılar (StrictMode'un çift effect'i, eşzamanlı 401'ler) tek refresh isteğini bekler
let refreshPromise = null

export function refreshSession() {
  if (!refreshPromise) {
    refreshPromise = api
      .post('/api/auth/refresh')
      .then((res) => {
        setAccessToken(res.data.data.accessToken)
        return res.data.data
      })
      .finally(() => {
        refreshPromise = null
      })
  }
  return refreshPromise
}
