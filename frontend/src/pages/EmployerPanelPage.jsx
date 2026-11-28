import { useEffect, useState } from 'react'
import { Link } from 'react-router-dom'
import { getMyCompany } from '../api/company'
import { parseApiError } from '../api/errors'
import { getMyJobs } from '../api/jobs'
import CompanyForm from '../components/CompanyForm'
import JobTable from '../components/JobTable'

export default function EmployerPanelPage() {
  // undefined: yükleniyor, null: profil yok
  const [company, setCompany] = useState(undefined)
  const [jobs, setJobs] = useState([])
  const [error, setError] = useState(null)

  useEffect(() => {
    Promise.all([getMyCompany(), getMyJobs()])
      .then(([companyData, jobsData]) => {
        setCompany(companyData)
        setJobs(jobsData)
      })
      .catch((err) => setError(parseApiError(err).message))
  }, [])

  function replaceJob(updated) {
    setJobs((list) => list.map((job) => (job.id === updated.id ? updated : job)))
  }

  function removeJob(id) {
    setJobs((list) => list.filter((job) => job.id !== id))
  }

  if (error) {
    return <div className="alert alert-danger">{error}</div>
  }
  if (company === undefined) {
    return <p>Yükleniyor...</p>
  }

  // İlan açmadan önce şirket profili gerekir
  if (company === null) {
    return (
      <>
        <h1 className="mb-3">İşveren paneli</h1>
        <div className="alert alert-info">İlan yayınlamadan önce şirket profilinizi oluşturun.</div>
        <div style={{ maxWidth: '40rem' }}>
          <CompanyForm initial={null} onSaved={setCompany} />
        </div>
      </>
    )
  }

  return (
    <>
      <h1 className="mb-4">İşveren paneli</h1>

      <section className="card mb-4">
        <div className="card-body">
          <div className="d-flex justify-content-between align-items-start">
            <div>
              <h2 className="h5 card-title mb-1">{company.name}</h2>
              {company.location && <p className="text-body-secondary mb-1">{company.location}</p>}
              {company.website && (
                <a href={company.website} target="_blank" rel="noreferrer">
                  {company.website}
                </a>
              )}
            </div>
            <Link className="btn btn-sm btn-outline-primary" to="/employer/company">
              Profili düzenle
            </Link>
          </div>
        </div>
      </section>

      <section>
        <div className="d-flex justify-content-between align-items-center mb-3">
          <h2 className="h4 mb-0">İlanlarım</h2>
          <Link className="btn btn-primary" to="/employer/jobs/new">
            Yeni ilan
          </Link>
        </div>
        <JobTable jobs={jobs} onChanged={replaceJob} onDeleted={removeJob} />
      </section>
    </>
  )
}
