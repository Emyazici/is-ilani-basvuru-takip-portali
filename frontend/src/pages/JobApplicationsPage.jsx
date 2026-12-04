import { useEffect, useState } from 'react'
import { Link, useParams } from 'react-router-dom'
import { getJobApplications } from '../api/applications'
import { parseApiError } from '../api/errors'
import { getMyJob } from '../api/jobs'
import StatusBadge from '../components/StatusBadge'
import { formatDate } from '../labels'

// İşverenin bir ilanına gelen başvurular
export default function JobApplicationsPage() {
  const { id } = useParams()
  const [job, setJob] = useState(null)
  const [applications, setApplications] = useState(undefined)
  const [error, setError] = useState(null)

  useEffect(() => {
    // Başka işverenin ilanı 403, olmayan ilan 404 döner
    Promise.all([getMyJob(id), getJobApplications(id)])
      .then(([jobData, list]) => {
        setJob(jobData)
        setApplications(list)
      })
      .catch((err) => setError(parseApiError(err).message))
  }, [id])

  if (error) {
    return (
      <>
        <div className="alert alert-danger">{error}</div>
        <Link to="/employer">Panele dön</Link>
      </>
    )
  }
  if (applications === undefined) {
    return <p>Yükleniyor...</p>
  }

  return (
    <>
      <h1 className="h3 mb-1">Başvurular</h1>
      <p className="text-body-secondary mb-3">{job.title}</p>

      {applications.length === 0 ? (
        <p className="text-body-secondary">Bu ilana henüz başvuru yok.</p>
      ) : (
        <div className="table-responsive">
          <table className="table align-middle">
            <thead>
              <tr>
                <th>Aday</th>
                <th>Aşama</th>
                <th>Tarih</th>
                <th className="text-end"></th>
              </tr>
            </thead>
            <tbody>
              {applications.map((app) => (
                <tr key={app.id}>
                  <td>{app.candidateName}</td>
                  <td><StatusBadge status={app.status} /></td>
                  <td>{formatDate(app.appliedAt)}</td>
                  <td className="text-end">
                    <Link className="btn btn-sm btn-outline-primary" to={`/employer/applications/${app.id}`}>
                      İncele
                    </Link>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}
      <Link className="d-inline-block mt-2" to="/employer">Panele dön</Link>
    </>
  )
}
