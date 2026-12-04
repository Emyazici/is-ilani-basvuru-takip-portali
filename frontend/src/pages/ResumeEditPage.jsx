import { useEffect, useState } from 'react'
import { Link, useNavigate } from 'react-router-dom'
import { parseApiError } from '../api/errors'
import { getMyResume } from '../api/resume'
import ResumeForm from '../components/ResumeForm'

export default function ResumeEditPage() {
  const navigate = useNavigate()
  const [resume, setResume] = useState(undefined)
  const [error, setError] = useState(null)

  useEffect(() => {
    getMyResume()
      .then(setResume)
      .catch((err) => setError(parseApiError(err).message))
  }, [])

  return (
    <div style={{ maxWidth: '40rem' }}>
      <h1 className="h3 mb-3">Özgeçmiş</h1>
      {error && <div className="alert alert-danger">{error}</div>}
      {resume === undefined && !error && <p>Yükleniyor...</p>}
      {resume !== undefined && <ResumeForm initial={resume} onSaved={() => navigate('/candidate')} />}
      <Link className="d-inline-block mt-3" to="/candidate">Panele dön</Link>
    </div>
  )
}
