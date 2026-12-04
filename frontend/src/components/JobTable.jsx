import { useState } from 'react'
import { Link } from 'react-router-dom'
import { changeJobStatus, deleteJob } from '../api/jobs'
import { parseApiError } from '../api/errors'
import { JOB_STATUS_LABELS, WORK_TYPE_LABELS, formatDate } from '../labels'

// İşverenin ilanları; durum değişikliği ve silme sonrası liste üst bileşende güncellenir
export default function JobTable({ jobs, onChanged, onDeleted }) {
  const [error, setError] = useState(null)
  const [busyId, setBusyId] = useState(null)

  async function run(id, action) {
    setBusyId(id)
    setError(null)
    try {
      await action()
    } catch (err) {
      setError(parseApiError(err).message)
    } finally {
      setBusyId(null)
    }
  }

  function toggleStatus(job) {
    const next = job.status === 'OPEN' ? 'CLOSED' : 'OPEN'
    run(job.id, async () => onChanged(await changeJobStatus(job.id, next)))
  }

  function remove(job) {
    if (!window.confirm(`"${job.title}" ilanı silinsin mi?`)) {
      return
    }
    run(job.id, async () => {
      await deleteJob(job.id)
      onDeleted(job.id)
    })
  }

  if (jobs.length === 0) {
    return <p className="text-body-secondary">Henüz ilanınız yok.</p>
  }

  return (
    <>
      {error && <div className="alert alert-danger">{error}</div>}
      <div className="table-responsive">
        <table className="table align-middle">
          <thead>
            <tr>
              <th>Başlık</th>
              <th>Çalışma tipi</th>
              <th>Durum</th>
              <th>Tarih</th>
              <th className="text-end">İşlemler</th>
            </tr>
          </thead>
          <tbody>
            {jobs.map((job) => (
              <tr key={job.id}>
                <td>{job.title}</td>
                <td>{WORK_TYPE_LABELS[job.workType]}</td>
                <td>
                  <span className={`badge ${job.status === 'OPEN' ? 'text-bg-success' : 'text-bg-secondary'}`}>
                    {JOB_STATUS_LABELS[job.status]}
                  </span>
                </td>
                <td>{formatDate(job.createdAt)}</td>
                <td className="text-end text-nowrap">
                  <Link className="btn btn-sm btn-outline-success me-1" to={`/employer/jobs/${job.id}/applications`}>
                    Başvurular
                  </Link>
                  <Link className="btn btn-sm btn-outline-primary me-1" to={`/employer/jobs/${job.id}/edit`}>
                    Düzenle
                  </Link>
                  <button
                    type="button"
                    className="btn btn-sm btn-outline-secondary me-1"
                    disabled={busyId === job.id}
                    onClick={() => toggleStatus(job)}
                  >
                    {job.status === 'OPEN' ? 'Kapat' : 'Yeniden aç'}
                  </button>
                  <button
                    type="button"
                    className="btn btn-sm btn-outline-danger"
                    disabled={busyId === job.id}
                    onClick={() => remove(job)}
                  >
                    Sil
                  </button>
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>
    </>
  )
}
