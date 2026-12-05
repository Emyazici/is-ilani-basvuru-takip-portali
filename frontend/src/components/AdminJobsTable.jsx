import { useEffect, useState } from 'react'
import { closeJobAsAdmin, getAdminJobs } from '../api/admin'
import { parseApiError } from '../api/errors'
import { JOB_STATUS_LABELS, formatDate } from '../labels'
import { publicJobUrl } from '../publicPages'

// Yönetici: tüm ilanlar, durum filtresi (istemcide), açık ilanı kapatma
export default function AdminJobsTable({ onJobClosed }) {
  const [jobs, setJobs] = useState(undefined)
  const [statusFilter, setStatusFilter] = useState('')
  const [error, setError] = useState(null)
  const [busyId, setBusyId] = useState(null)

  useEffect(() => {
    getAdminJobs()
      .then(setJobs)
      .catch((err) => setError(parseApiError(err).message))
  }, [])

  async function close(job) {
    if (!window.confirm(`"${job.title}" ilanı kapatılsın mı? Yayından kalkar, yönetici yeniden açamaz.`)) {
      return
    }
    setBusyId(job.id)
    setError(null)
    try {
      const updated = await closeJobAsAdmin(job.id)
      setJobs((current) => current.map((item) => (item.id === updated.id ? updated : item)))
      onJobClosed()
    } catch (err) {
      setError(parseApiError(err).message)
    } finally {
      setBusyId(null)
    }
  }

  if (jobs === undefined) {
    return error ? <div className="alert alert-danger">{error}</div> : <p>Yükleniyor...</p>
  }

  const visible = statusFilter ? jobs.filter((job) => job.status === statusFilter) : jobs

  return (
    <>
      {error && <div className="alert alert-danger">{error}</div>}
      <div className="d-flex align-items-center gap-2 mb-3">
        <label htmlFor="statusFilter" className="form-label mb-0">
          Durum
        </label>
        <select
          id="statusFilter"
          className="form-select form-select-sm w-auto"
          value={statusFilter}
          onChange={(e) => setStatusFilter(e.target.value)}
        >
          <option value="">Tümü</option>
          {Object.entries(JOB_STATUS_LABELS).map(([value, label]) => (
            <option key={value} value={value}>
              {label}
            </option>
          ))}
        </select>
        <span className="text-body-secondary small">{visible.length} ilan</span>
      </div>

      <div className="table-responsive">
        <table className="table align-middle">
          <thead>
            <tr>
              <th>Başlık</th>
              <th>Şirket</th>
              <th>Durum</th>
              <th>Başvuru</th>
              <th>Tarih</th>
              <th className="text-end"></th>
            </tr>
          </thead>
          <tbody>
            {visible.map((job) => (
              <tr key={job.id}>
                <td>{job.title}</td>
                <td>{job.companyName}</td>
                <td>
                  <span className={`badge ${job.status === 'OPEN' ? 'text-bg-success' : 'text-bg-secondary'}`}>
                    {JOB_STATUS_LABELS[job.status]}
                  </span>
                </td>
                <td>{job.applicationCount}</td>
                <td>{formatDate(job.createdAt)}</td>
                <td className="text-end text-nowrap">
                  {/* Kapalı ilanın herkese açık sayfası yok (404) */}
                  {job.status === 'OPEN' && (
                    <>
                      <a className="btn btn-sm btn-outline-primary me-1" href={publicJobUrl(job.id)}>
                        Görüntüle
                      </a>
                      <button
                        type="button"
                        className="btn btn-sm btn-outline-danger"
                        disabled={busyId === job.id}
                        onClick={() => close(job)}
                      >
                        Kapat
                      </button>
                    </>
                  )}
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>
    </>
  )
}
