// Herkese açık ilan sayfaları Spring Boot'ta (Thymeleaf); React router'ı değil, tam sayfa geçişi kullanılır
const SERVER_URL = import.meta.env.VITE_API_URL ?? ''

export const PUBLIC_JOBS_URL = `${SERVER_URL}/jobs`

export function publicJobUrl(id) {
  return `${SERVER_URL}/jobs/${id}`
}
