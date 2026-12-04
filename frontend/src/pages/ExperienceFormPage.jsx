import { useEffect, useState } from 'react'
import { Link, useNavigate, useParams, useSearchParams } from 'react-router-dom'
import { parseApiError } from '../api/errors'
import { createExperience, getMyExperience, updateExperience } from '../api/resume'
import FormField from '../components/FormField'
import { EXPERIENCE_TYPE_LABELS } from '../labels'

// /candidate/experiences/new?type=EDUCATION → yeni kayıt, /candidate/experiences/:id/edit → düzenleme
export default function ExperienceFormPage() {
  const { id } = useParams()
  const isEdit = id !== undefined
  const [searchParams] = useSearchParams()
  const navigate = useNavigate()

  const initialType = searchParams.get('type') === 'EDUCATION' ? 'EDUCATION' : 'EXPERIENCE'
  const [form, setForm] = useState({
    type: initialType,
    title: '',
    organization: '',
    startDate: '',
    endDate: '',
    description: '',
  })
  const [loading, setLoading] = useState(isEdit)
  const [error, setError] = useState(null)
  // Düzenlenecek kayıt yüklenemediyse form gösterilmez
  const [loadFailed, setLoadFailed] = useState(false)
  const [fieldErrors, setFieldErrors] = useState({})
  const [submitting, setSubmitting] = useState(false)

  useEffect(() => {
    if (!isEdit) {
      return
    }
    getMyExperience(id)
      .then((item) =>
        setForm({
          type: item.type,
          title: item.title,
          organization: item.organization,
          startDate: item.startDate,
          endDate: item.endDate ?? '',
          description: item.description ?? '',
        }),
      )
      // Başka adayın kaydı 403, olmayan kayıt 404 döner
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
    // Boş tarih alanı "" yerine null gider; bitiş boşsa devam ediyor demektir
    const payload = { ...form, startDate: form.startDate || null, endDate: form.endDate || null }
    try {
      if (isEdit) {
        await updateExperience(id, payload)
      } else {
        await createExperience(payload)
      }
      navigate('/candidate')
    } catch (err) {
      const parsed = parseApiError(err)
      setError(parsed.message)
      setFieldErrors(parsed.fieldErrors)
    } finally {
      setSubmitting(false)
    }
  }

  const isEducation = form.type === 'EDUCATION'
  const typeLabel = EXPERIENCE_TYPE_LABELS[form.type]
  // Düzenlemede kaydın türü yüklenmeden bilinmez
  let heading = `${typeLabel} ekle`
  if (isEdit) {
    heading = loading || loadFailed ? 'Kaydı düzenle' : `${typeLabel} kaydını düzenle`
  }

  return (
    <div style={{ maxWidth: '40rem' }}>
      <h1 className="h3 mb-3">{heading}</h1>
      {error && <div className="alert alert-danger">{error}</div>}

      {loading && <p>Yükleniyor...</p>}
      {loadFailed && <Link to="/candidate">Panele dön</Link>}
      {!loading && !loadFailed && (
        <form onSubmit={handleSubmit} noValidate>
          <FormField name="type" label="Tür" as="select" value={form.type} onChange={handleChange} error={fieldErrors.type}>
            {Object.entries(EXPERIENCE_TYPE_LABELS).map(([value, label]) => (
              <option key={value} value={value}>{label}</option>
            ))}
          </FormField>
          <FormField
            name="title"
            label={isEducation ? 'Bölüm / derece' : 'Pozisyon'}
            value={form.title}
            onChange={handleChange}
            error={fieldErrors.title}
          />
          <FormField
            name="organization"
            label={isEducation ? 'Okul' : 'Şirket'}
            value={form.organization}
            onChange={handleChange}
            error={fieldErrors.organization}
          />
          <div className="row">
            <div className="col-md-6">
              <FormField
                name="startDate"
                label="Başlangıç tarihi"
                type="date"
                value={form.startDate}
                onChange={handleChange}
                error={fieldErrors.startDate}
              />
            </div>
            <div className="col-md-6">
              <FormField
                name="endDate"
                label="Bitiş tarihi (devam ediyorsa boş bırakın)"
                type="date"
                value={form.endDate}
                onChange={handleChange}
                error={fieldErrors.endDate}
              />
            </div>
          </div>
          <FormField
            name="description"
            label="Açıklama"
            as="textarea"
            rows={4}
            value={form.description}
            onChange={handleChange}
            error={fieldErrors.description}
          />
          <button type="submit" className="btn btn-primary me-2" disabled={submitting}>
            {submitting ? 'Kaydediliyor...' : 'Kaydet'}
          </button>
          <Link className="btn btn-outline-secondary" to="/candidate">Vazgeç</Link>
        </form>
      )}
    </div>
  )
}
