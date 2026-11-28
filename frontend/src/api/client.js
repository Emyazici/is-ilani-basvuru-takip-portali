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

// Refresh de başarısız olursa AuthProvider oturumu kapatır
let onSessionExpired = null

export function setSessionExpiredHandler(handler) {
  onSessionExpired = handler
}

// Auth uçları token istemez; süresi dolmuş token gönderilmesin
const PUBLIC_URLS = ['/api/auth/login', '/api/auth/register', '/api/auth/refresh', '/api/auth/logout']

// Diğer isteklere Bearer token eklenir
api.interceptors.request.use((config) => {
  if (accessToken && !PUBLIC_URLS.includes(config.url)) {
    config.headers.Authorization = `Bearer ${accessToken}`
  }
  return config
})

// Bu uçların 401'i "token süresi doldu" anlamına gelmez; yenileme denenmez
const NO_RETRY_URLS = ['/api/auth/login', '/api/auth/register', '/api/auth/refresh']

// 401'de token sessizce yenilenir ve istek bir kez tekrarlanır
api.interceptors.response.use(
  (response) => response,
  async (error) => {
    const original = error.config
    const skip =
      error.response?.status !== 401 ||
      !original ||
      original._retry ||
      NO_RETRY_URLS.includes(original.url)
    if (skip) {
      return Promise.reject(error)
    }

    // _retry: yeni token ile de 401 gelirse sonsuz döngüye girilmez
    original._retry = true
    try {
      await refreshSession()
      return api(original)
    } catch (refreshError) {
      setAccessToken(null)
      onSessionExpired?.()
      return Promise.reject(refreshError)
    }
  },
)
