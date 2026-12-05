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

// Remotive'in job_type değerleri; bilinmeyen değer olduğu gibi gösterilir
export const REMOTE_JOB_TYPE_LABELS = {
  full_time: 'Tam zamanlı',
  part_time: 'Yarı zamanlı',
  contract: 'Sözleşmeli',
  freelance: 'Serbest',
  internship: 'Staj',
  other: 'Diğer',
}

// Backend LocalDate'i "2026-12-02" olarak gönderir; new Date(metin) UTC sayacağı için parçalanır
export function formatLocalDate(dateString) {
  const [year, month, day] = dateString.split('-').map(Number)
  return new Date(year, month - 1, day).toLocaleDateString('tr-TR')
}
