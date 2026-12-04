import { useEffect, useState } from 'react'
import { Link, useParams } from 'react-router-dom'
import { getMyApplication } from '../api/applications'
import { parseApiError } from '../api/errors'
import StatusBadge from '../components/StatusBadge'
import StatusHistory from '../components/StatusHistory'
import { formatDate } from '../labels'

// Adayın tek başvurusu: güncel aşama ve aşama geçmişi
export default function CandidateApplicationPage() {
  const { id } = useParams()
  const [application, setApplication] = useState(undefined)
  const [error, setError] = useState(null)

  useEffect(() => {
    getMyApplication(id)
      .then(setApplication)
      .catch((err) => setError(parseApiError(err).message))
  }, [id])

  if (error) {
    return (
      <>
        <div className="alert alert-danger">{error}</div>
        <Link to="/candidate">Panele dön</Link>
      </>
    )
  }
  if (application === undefined) {
    return <p>Yükleniyor...</p>
  }

  return (
    <div style={{ maxWidth: '48rem' }}>
      <h1 className="h3 mb-1">{application.jobTitle}</h1>
      <p className="text-body-secondary mb-3">
        {application.companyName} · Başvuru: {formatDate(application.appliedAt)}
        {application.jobStatus === 'CLOSED' && ' · İlan kapandı'}
      </p>

      <p>Güncel aşama: <StatusBadge status={application.status} /></p>

      <h2 className="h5 mt-4">Ön yazı</h2>
      {application.coverLetter ? (
        <p style={{ whiteSpace: 'pre-line' }}>{application.coverLetter}</p>
      ) : (
        <p className="text-body-secondary">Ön yazı eklenmedi.</p>
      )}

      <h2 className="h5 mt-4">Aşama geçmişi</h2>
      <StatusHistory history={application.history} />

      <Link className="d-inline-block mt-3" to="/candidate">Panele dön</Link>
    </div>
  )
}
