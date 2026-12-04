import { useEffect, useState } from 'react'
import { Link, useParams } from 'react-router-dom'
import { changeApplicationStatus, getEmployerApplication } from '../api/applications'
import { parseApiError } from '../api/errors'
import ResumeView from '../components/ResumeView'
import StatusBadge from '../components/StatusBadge'
import StatusHistory from '../components/StatusHistory'
import { APPLICATION_STATUS_LABELS, formatDate } from '../labels'

// İşverenin başvuru detayı: aday, ön yazı, özgeçmiş, geçmiş ve aşama güncelleme
export default function EmployerApplicationPage() {
  const { id } = useParams()
  const [application, setApplication] = useState(undefined)
  const [loadError, setLoadError] = useState(null)
  const [nextStatus, setNextStatus] = useState('')
  const [error, setError] = useState(null)
  const [message, setMessage] = useState(null)
  const [saving, setSaving] = useState(false)

  useEffect(() => {
    getEmployerApplication(id)
      .then(setApplication)
      .catch((err) => setLoadError(parseApiError(err).message))
  }, [id])

  async function handleStatusChange(e) {
    e.preventDefault()
    setSaving(true)
    setError(null)
    setMessage(null)
    try {
      setApplication(await changeApplicationStatus(id, nextStatus))
      setNextStatus('')
      setMessage('Aşama güncellendi')
    } catch (err) {
      setError(parseApiError(err).message)
    } finally {
      setSaving(false)
    }
  }

  if (loadError) {
    return (
      <>
        <div className="alert alert-danger">{loadError}</div>
        <Link to="/employer">Panele dön</Link>
      </>
    )
  }
  if (application === undefined) {
    return <p>Yükleniyor...</p>
  }

  return (
    <div style={{ maxWidth: '56rem' }}>
      <h1 className="h3 mb-1">{application.candidateName}</h1>
      <p className="text-body-secondary mb-3">
        {application.candidateEmail} · {application.jobTitle} · Başvuru: {formatDate(application.appliedAt)}
      </p>

      <section className="card mb-4">
        <div className="card-body">
          <p className="mb-2">Güncel aşama: <StatusBadge status={application.status} /></p>
          {error && <div className="alert alert-danger">{error}</div>}
          {message && <div className="alert alert-success">{message}</div>}
          {/* Seçenekler backend'in geçiş kuralından gelir; son durumda form gösterilmez */}
          {application.nextStatuses.length === 0 ? (
            <p className="text-body-secondary mb-0">Başvuru son aşamada, değiştirilemez.</p>
          ) : (
            <form className="d-flex gap-2" onSubmit={handleStatusChange}>
              <select
                className="form-select"
                style={{ maxWidth: '16rem' }}
                aria-label="Yeni aşama"
                value={nextStatus}
                onChange={(e) => setNextStatus(e.target.value)}
              >
                <option value="">Yeni aşama seçin</option>
                {application.nextStatuses.map((status) => (
                  <option key={status} value={status}>{APPLICATION_STATUS_LABELS[status]}</option>
                ))}
              </select>
              <button type="submit" className="btn btn-primary" disabled={!nextStatus || saving}>
                {saving ? 'Kaydediliyor...' : 'Güncelle'}
              </button>
            </form>
          )}
        </div>
      </section>

      <h2 className="h5">Ön yazı</h2>
      {application.coverLetter ? (
        <p style={{ whiteSpace: 'pre-line' }}>{application.coverLetter}</p>
      ) : (
        <p className="text-body-secondary">Ön yazı eklenmedi.</p>
      )}

      <h2 className="h5 mt-4">Özgeçmiş</h2>
      {application.resume ? (
        <ResumeView resume={application.resume} />
      ) : (
        <p className="text-body-secondary">Adayın özgeçmişi bulunamadı.</p>
      )}

      <h2 className="h5 mt-4">Aşama geçmişi</h2>
      <StatusHistory history={application.history} />

      <Link className="d-inline-block mt-3" to={`/employer/jobs/${application.jobId}/applications`}>
        Başvurulara dön
      </Link>
    </div>
  )
}
