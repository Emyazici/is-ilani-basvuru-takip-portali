// Backend enum değerlerinin Türkçe karşılıkları
export const WORK_TYPE_LABELS = {
  ONSITE: 'İş yerinde',
  REMOTE: 'Uzaktan',
  HYBRID: 'Hibrit',
}

export const JOB_STATUS_LABELS = {
  OPEN: 'Açık',
  CLOSED: 'Kapalı',
}

export function formatDate(isoString) {
  return new Date(isoString).toLocaleDateString('tr-TR')
}

export const EXPERIENCE_TYPE_LABELS = {
  EXPERIENCE: 'Deneyim',
  EDUCATION: 'Eğitim',
}

// Backend LocalDate'i "2024-06-01" olarak gönderir; ekranda "Haziran 2024"
export function formatMonth(dateString) {
  const [year, month] = dateString.split('-').map(Number)
  return new Date(year, month - 1).toLocaleDateString('tr-TR', { month: 'long', year: 'numeric' })
}

export const APPLICATION_STATUS_LABELS = {
  APPLIED: 'Başvuruldu',
  REVIEWING: 'İnceleniyor',
  INTERVIEW: 'Mülakat',
  OFFER: 'Teklif',
  REJECTED: 'Reddedildi',
}

// Bootstrap rozet sınıfları
export const APPLICATION_STATUS_BADGES = {
  APPLIED: 'text-bg-secondary',
  REVIEWING: 'text-bg-info',
  INTERVIEW: 'text-bg-primary',
  OFFER: 'text-bg-success',
  REJECTED: 'text-bg-danger',
}

export function formatDateTime(isoString) {
  return new Date(isoString).toLocaleString('tr-TR', { dateStyle: 'medium', timeStyle: 'short' })
}
