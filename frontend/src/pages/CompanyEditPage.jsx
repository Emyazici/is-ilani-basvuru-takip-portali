import { useEffect, useState } from 'react'
import { Link, useNavigate } from 'react-router-dom'
import { getMyCompany } from '../api/company'
import { parseApiError } from '../api/errors'
import CompanyForm from '../components/CompanyForm'

export default function CompanyEditPage() {
  const navigate = useNavigate()
  const [company, setCompany] = useState(undefined)
  const [error, setError] = useState(null)

  useEffect(() => {
    getMyCompany()
      .then(setCompany)
      .catch((err) => setError(parseApiError(err).message))
  }, [])

  return (
    <div style={{ maxWidth: '40rem' }}>
      <h1 className="h3 mb-3">Şirket profili</h1>
      {error && <div className="alert alert-danger">{error}</div>}
      {company === undefined && !error && <p>Yükleniyor...</p>}
      {company !== undefined && (
        <CompanyForm initial={company} onSaved={() => navigate('/employer')} />
      )}
      <Link className="d-inline-block mt-3" to="/employer">Panele dön</Link>
    </div>
  )
}
