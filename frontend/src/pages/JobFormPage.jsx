import { useEffect, useState } from 'react'
import { Link, useNavigate, useParams } from 'react-router-dom'
import { parseApiError } from '../api/errors'
import { createJob, getMyJob, updateJob } from '../api/jobs'
import FormField from '../components/FormField'
import { WORK_TYPE_LABELS } from '../labels'

const EMPTY_FORM = { title: '', description: '', location: '', workType: 'ONSITE', salaryRange: '' }

// /employer/jobs/new → yeni ilan, /employer/jobs/:id/edit → düzenleme
export default function JobFormPage() {
  const { id } = useParams()
  const isEdit = id !== undefined
  const navigate = useNavigate()

  const [form, setForm] = useState(EMPTY_FORM)
  const [loading, setLoading] = useState(isEdit)
  const [error, setError] = useState(null)
  // Düzenlenecek ilan yüklenemediyse form gösterilmez
  const [loadFailed, setLoadFailed] = useState(false)
  const [fieldErrors, setFieldErrors] = useState({})
  const [submitting, setSubmitting] = useState(false)

  useEffect(() => {
    if (!isEdit) {
      return
    }
    getMyJob(id)
      .then((job) =>
        setForm({
          title: job.title,
          description: job.description,
          location: job.location ?? '',
          workType: job.workType,
          salaryRange: job.salaryRange ?? '',
        }),
      )
      // Başka işverenin ilanı 403, olmayan ilan 404 döner
      .catch((err) => {
        setError(parseApiError(err).message)
        setLoadFailed(true)
      })
      .finally(() => setLoading(false))
  }, [id, isEdit])

  function handleChange(e) {
    setForm({ ...form, [e.target.name]: e.target.value })
  }

  async function handleSubmit(e) {
    e.preventDefault()
    setSubmitting(true)
    setError(null)
    setFieldErrors({})
    try {
      if (isEdit) {
        await updateJob(id, form)
      } else {
        await createJob(form)
      }
      navigate('/employer')
    } catch (err) {
      const parsed = parseApiError(err)
      setError(parsed.message)
      setFieldErrors(parsed.fieldErrors)
    } finally {
      setSubmitting(false)
    }
  }

  return (
    <div style={{ maxWidth: '48rem' }}>
      <h1 className="h3 mb-3">{isEdit ? 'İlanı düzenle' : 'Yeni ilan'}</h1>
      {error && <div className="alert alert-danger">{error}</div>}

      {loading && <p>Yükleniyor...</p>}
      {loadFailed && <Link to="/employer">Panele dön</Link>}
      {!loading && !loadFailed && (
        <form onSubmit={handleSubmit} noValidate>
          <FormField name="title" label="Başlık" value={form.title} onChange={handleChange} error={fieldErrors.title} />
          <FormField
            name="description"
            label="Açıklama"
            as="textarea"
            rows={8}
            value={form.description}
            onChange={handleChange}
            error={fieldErrors.description}
          />
          <div className="row">
            <div className="col-md-4">
              <FormField
                name="workType"
                label="Çalışma tipi"
                as="select"
                value={form.workType}
                onChange={handleChange}
                error={fieldErrors.workType}
              >
                {Object.entries(WORK_TYPE_LABELS).map(([value, label]) => (
                  <option key={value} value={value}>{label}</option>
                ))}
              </FormField>
            </div>
            <div className="col-md-4">
              <FormField name="location" label="Konum" value={form.location} onChange={handleChange} error={fieldErrors.location} />
            </div>
            <div className="col-md-4">
              <FormField
                name="salaryRange"
                label="Maaş aralığı"
                placeholder="ör. 50.000 - 70.000 TL"
                value={form.salaryRange}
                onChange={handleChange}
                error={fieldErrors.salaryRange}
              />
            </div>
          </div>
          <button type="submit" className="btn btn-primary me-2" disabled={submitting}>
            {submitting ? 'Kaydediliyor...' : 'Kaydet'}
          </button>
          <Link className="btn btn-outline-secondary" to="/employer">Vazgeç</Link>
        </form>
      )}
    </div>
  )
}
