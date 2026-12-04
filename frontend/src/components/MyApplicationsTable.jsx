import { useEffect, useState } from 'react'
import { Link } from 'react-router-dom'
import { getMyApplications } from '../api/applications'
import { parseApiError } from '../api/errors'
import { PUBLIC_JOBS_URL } from '../publicPages'
import { formatDate } from '../labels'
import StatusBadge from './StatusBadge'

// Aday panelindeki "Başvurularım"
export default function MyApplicationsTable() {
  const [applications, setApplications] = useState(undefined)
  const [error, setError] = useState(null)

  useEffect(() => {
    getMyApplications()
      .then(setApplications)
      .catch((err) => setError(parseApiError(err).message))
  }, [])

  return (
    <section className="mb-4">
      <h2 className="h4 mb-2">Başvurularım</h2>
      {error && <div className="alert alert-danger">{error}</div>}
      {applications === undefined && !error && <p>Yükleniyor...</p>}
      {applications?.length === 0 && (
        <p className="text-body-secondary">
          Henüz başvurunuz yok. <a href={PUBLIC_JOBS_URL}>Açık ilanlara göz atın.</a>
        </p>
      )}
      {applications?.length > 0 && (
        <div className="table-responsive">
          <table className="table align-middle">
            <thead>
              <tr>
                <th>İlan</th>
                <th>Şirket</th>
                <th>Aşama</th>
                <th>Tarih</th>
                <th className="text-end"></th>
              </tr>
            </thead>
            <tbody>
              {applications.map((app) => (
                <tr key={app.id}>
                  <td>{app.jobTitle}</td>
                  <td>{app.companyName}</td>
                  <td><StatusBadge status={app.status} /></td>
                  <td>{formatDate(app.appliedAt)}</td>
                  <td className="text-end">
                    <Link className="btn btn-sm btn-outline-primary" to={`/candidate/applications/${app.id}`}>
                      Ayrıntı
                    </Link>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}
    </section>
  )
}
