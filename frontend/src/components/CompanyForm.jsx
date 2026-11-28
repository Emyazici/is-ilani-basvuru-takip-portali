import { useState } from 'react'
import { saveMyCompany } from '../api/company'
import { parseApiError } from '../api/errors'
import FormField from './FormField'

// Aynı form profili hem oluşturur hem günceller (backend'de tek PUT ucu)
export default function CompanyForm({ initial, onSaved }) {
  const [form, setForm] = useState({
    name: initial?.name ?? '',
    description: initial?.description ?? '',
    website: initial?.website ?? '',
    location: initial?.location ?? '',
  })
  const [error, setError] = useState(null)
  const [fieldErrors, setFieldErrors] = useState({})
  const [submitting, setSubmitting] = useState(false)

  function handleChange(e) {
    setForm({ ...form, [e.target.name]: e.target.value })
  }

  async function handleSubmit(e) {
    e.preventDefault()
    setSubmitting(true)
    setError(null)
    setFieldErrors({})
    try {
      onSaved(await saveMyCompany(form))
    } catch (err) {
      const parsed = parseApiError(err)
      setError(parsed.message)
      setFieldErrors(parsed.fieldErrors)
    } finally {
      setSubmitting(false)
    }
  }

  return (
    <form onSubmit={handleSubmit} noValidate>
      {error && <div className="alert alert-danger">{error}</div>}
      <FormField name="name" label="Şirket adı" value={form.name} onChange={handleChange} error={fieldErrors.name} />
      <FormField
        name="description"
        label="Açıklama"
        as="textarea"
        rows={4}
        value={form.description}
        onChange={handleChange}
        error={fieldErrors.description}
      />
      <FormField
        name="website"
        label="Web sitesi"
        type="url"
        placeholder="https://"
        value={form.website}
        onChange={handleChange}
        error={fieldErrors.website}
      />
      <FormField name="location" label="Konum" value={form.location} onChange={handleChange} error={fieldErrors.location} />
      <button type="submit" className="btn btn-primary" disabled={submitting}>
        {submitting ? 'Kaydediliyor...' : 'Kaydet'}
      </button>
    </form>
  )
}
