import { useEffect, useState } from 'react'
import { useSearchParams } from 'react-router-dom'
import { parseApiError } from '../api/errors'
import { getRemoteJobs } from '../api/remoteJobs'
import { REMOTE_JOB_TYPE_LABELS, formatDateTime, formatLocalDate } from '../labels'

// Remotive şartları: girişsiz açılır, kaynak belirtilir, her ilan Remotive'deki sayfasına bağlanır
export default function RemoteJobsPage() {
  // Filtreler adres çubuğunda: sayfa yenilenince ve geri tuşunda korunur (Thymeleaf listesi gibi)
  const [searchParams, setSearchParams] = useSearchParams()
  const q = searchParams.get('q') ?? ''
  const category = searchParams.get('category') ?? ''

  // Arama kutusu adresteki q'yu izler: geri/ileri tuşu ve Temizle kutuyu da günceller
  const [keyword, setKeyword] = useState(q)
  const [prevQ, setPrevQ] = useState(q)
  if (q !== prevQ) {
    setPrevQ(q)
    setKeyword(q)
  }
  const [result, setResult] = useState(undefined)
  const [error, setError] = useState(null)

  useEffect(() => {
    setError(null)
    getRemoteJobs({ q, category })
      .then(setResult)
      .catch((err) => setError(parseApiError(err).message))
  }, [q, category])

  function updateFilters(next) {
    const params = {}
    if (next.q) params.q = next.q
    if (next.category) params.category = next.category
    setSearchParams(params)
  }

  function handleSubmit(event) {
    event.preventDefault()
    updateFilters({ q: keyword.trim(), category })
  }

  function clearFilters() {
    // Gönderilmemiş metin de silinsin (q zaten boşsa yukarıdaki eşitleme çalışmaz)
    setKeyword('')
    setSearchParams({})
  }

  return (
    <>
      <h1 className="mb-1">Uzaktan ilanlar</h1>
      <p className="text-body-secondary">
        Kaynak:{' '}
        <a href="https://remotive.com" target="_blank" rel="noopener noreferrer">
          Remotive
        </a>
        {result?.fetchedAt && <> · Son güncelleme: {formatDateTime(result.fetchedAt)}</>}
      </p>

      <form className="row g-2 mb-4" onSubmit={handleSubmit}>
        <div className="col-md-6">
          <label htmlFor="q" className="visually-hidden">
            Başlık, şirket veya etikette ara
          </label>
          <input
            id="q"
            type="search"
            className="form-control"
            placeholder="Başlık, şirket veya etikette ara"
            maxLength={100}
            value={keyword}
            onChange={(e) => setKeyword(e.target.value)}
          />
        </div>
        <div className="col-md-3">
          <label htmlFor="category" className="visually-hidden">
            Kategori
          </label>
          {/* Kategori seçilince hemen uygulanır */}
          <select
            id="category"
            className="form-select"
            value={category}
            onChange={(e) => updateFilters({ q, category: e.target.value })}
          >
            <option value="">Tüm kategoriler</option>
            {result?.categories.map((name) => (
              <option key={name} value={name}>
                {name}
              </option>
            ))}
          </select>
        </div>
        <div className="col-md-3 d-flex gap-2">
          <button type="submit" className="btn btn-primary flex-grow-1">
            Ara
          </button>
          {(q || category) && (
            <button type="button" className="btn btn-outline-secondary" onClick={clearFilters}>
              Temizle
            </button>
          )}
        </div>
      </form>

      {error && <div className="alert alert-danger">{error}</div>}
      {result === undefined && !error && <p>Yükleniyor...</p>}

      {result && !result.available && (
        <div className="alert alert-warning">
          Uzaktan ilanlar şu an yüklenemiyor. Lütfen daha sonra tekrar deneyin.
        </div>
      )}

      {result?.available && (
        <>
          <p className="text-body-secondary">{result.jobs.length} ilan</p>
          {result.jobs.length === 0 && <p>Aramanıza uygun uzaktan ilan bulunamadı.</p>}
          {result.jobs.map((job) => (
            <RemoteJobCard key={job.id} job={job} />
          ))}
        </>
      )}
    </>
  )
}

function RemoteJobCard({ job }) {
  const details = [
    job.category,
    REMOTE_JOB_TYPE_LABELS[job.jobType] ?? job.jobType,
    job.location && `Konum: ${job.location}`,
    job.salary,
  ].filter(Boolean)

  return (
    <div className="card mb-3">
      <div className="card-body">
        <div className="d-flex justify-content-between align-items-start gap-3">
          <div>
            <h2 className="h5 card-title mb-1">{job.title}</h2>
            <p className="mb-2 text-body-secondary">{job.companyName}</p>
          </div>
          {job.publishedOn && (
            <small className="text-body-secondary text-nowrap">{formatLocalDate(job.publishedOn)}</small>
          )}
        </div>
        <p className="mb-2 small">{details.join(' · ')}</p>
        {job.tags.length > 0 && (
          <div className="mb-3 d-flex flex-wrap gap-1">
            {job.tags.map((tag) => (
              <span key={tag} className="badge text-bg-light border">
                {tag}
              </span>
            ))}
          </div>
        )}
        {/* Ayrıntı ve başvuru Remotive'de; yeni sekme, opener erişimi kapalı */}
        <a className="btn btn-sm btn-outline-primary" href={job.url} target="_blank" rel="noopener noreferrer">
          Remotive'de gör
        </a>
      </div>
    </div>
  )
}
