import { api } from './client'

// Remotive ilanları backend üzerinden gelir (girişsiz uç, sunucu önbelleğe alır)
export async function getRemoteJobs({ q, category }) {
  const res = await api.get('/api/public/remote-jobs', {
    params: { q: q || undefined, category: category || undefined },
  })
  return res.data.data
}
