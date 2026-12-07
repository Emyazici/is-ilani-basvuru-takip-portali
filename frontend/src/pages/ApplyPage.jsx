import { useEffect, useState } from 'react'
import { Link, useNavigate, useParams } from 'react-router-dom'
import { applyToJob, getJobForApply } from '../api/applications'
import { useAuth } from '../context/AuthContext'
import { parseApiError } from '../api/errors'
import { getMyResume } from '../api/resume'
import FormField from '../components/FormField'
import { WORK_TYPE_LABELS } from '../labels'
import { PUBLIC_JOBS_URL, publicJobUrl } from '../publicPages'
import { ROLE_HOME, ROLE_LABELS } from '../roles'

// Thymeleaf ilan detayındaki "Başvur" bağlantısı buraya gelir. Girişsiz kullanıcıyı
// ProtectedRoute giriş sayfasına gönderir, girişten sonra buraya geri döner.
export default function ApplyPage() {
  const { id } = useParams()
  const navigate = useNavigate()
  const { user } = useAuth()
  const isCandidate = user.role === 'CANDIDATE'

  const [job, setJob] = useState(undefined)
  const [hasResume, setHasResume] = useState(undefined)
  const [loadError, setLoadError] = useState(null)
  const [coverLetter, setCoverLetter] = useState('')
  const [error, setError] = useState(null)
  const [alreadyApplied, setAlreadyApplied] = useState(false)
  const [fieldErrors, setFieldErrors] = useState({})
  const [submitting, setSubmitting] = useState(false)

  useEffect(() => {
    // Aday olmayanın istekleri backend'de zaten reddedilir; hiç gönderilmez
    if (!isCandidate) return
    Promise.all([getJobForApply(id), getMyResume()])
      .then(([jobData, resume]) => {
        setJob(jobData)
        setHasResume(resume !== null)
      })
      // Kapalı ya da olmayan ilan 404 döner; form gösterilmez
      .catch((err) => setLoadError(parseApiError(err).message))
  }, [id, isCandidate])

  async function handleSubmit(e) {
    e.preventDefault()
    setSubmitting(true)
    setError(null)
    setFieldErrors({})
    try {
      const application = await applyToJob(id, coverLetter)
      navigate(`/candidate/applications/${application.id}`)
    } catch (err) {
      const parsed = parseApiError(err)
      setError(parsed.message)
      setFieldErrors(parsed.fieldErrors)
      setAlreadyApplied(err.response?.status === 409)
    } finally {
      setSubmitting(false)
    }
  }

  if (!isCandidate) {
    return (
      <>
        <h1 className="h3 mb-3">İlana başvur</h1>
        <div className="alert alert-info">
          İlanlara yalnızca aday hesapları başvurabilir. {ROLE_LABELS[user.role]} hesabıyla giriş yaptınız.
        </div>
        <a className="me-3" href={publicJobUrl(id)}>İlana dön</a>
        <Link to={ROLE_HOME[user.role]}>{ROLE_LABELS[user.role]} paneline git</Link>
      </>
    )
  }
  if (loadError) {
    return (
      <>
        <h1 className="h3 mb-3">İlana başvur</h1>
        <div className="alert alert-warning">{loadError}. İlan kaldırılmış ya da başvuruya kapanmış olabilir.</div>
        <a href={PUBLIC_JOBS_URL}>Açık ilanlara dön</a>
      </>
    )
  }
  if (job === undefined) {
    return <p>Yükleniyor...</p>
  }

  return (
    <div style={{ maxWidth: '48rem' }}>
      <h1 className="h3 mb-1">İlana başvur</h1>
      <p className="mb-3">
        <a href={publicJobUrl(job.id)}>{job.title}</a> · {job.companyName} · {WORK_TYPE_LABELS[job.workType]}
        {job.location && ` · ${job.location}`}
      </p>

      {!hasResume ? (
        <div className="alert alert-info">
          Başvuru yapmadan önce özgeçmişinizi oluşturun. <Link to="/candidate">Aday paneline git</Link>
        </div>
      ) : (
        <form onSubmit={handleSubmit} noValidate>
          {error && (
            <div className="alert alert-danger">
              {error}
              {alreadyApplied && (
                <>
                  {' '}<Link to="/candidate">Başvurularım</Link>
                </>
              )}
            </div>
          )}
          <p className="text-body-secondary">İşveren başvurunuzla birlikte güncel özgeçmişinizi görür.</p>
          <FormField
            name="coverLetter"
            label="Ön yazı (isteğe bağlı)"
            as="textarea"
            rows={6}
            value={coverLetter}
            onChange={(e) => setCoverLetter(e.target.value)}
            error={fieldErrors.coverLetter}
          />
          <button type="submit" className="btn btn-primary me-2" disabled={submitting}>
            {submitting ? 'Gönderiliyor...' : 'Başvur'}
          </button>
          <a className="btn btn-outline-secondary" href={publicJobUrl(job.id)}>Vazgeç</a>
        </form>
      )}
    </div>
  )
}
