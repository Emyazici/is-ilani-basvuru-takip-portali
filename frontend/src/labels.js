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
