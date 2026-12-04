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
