import { useState } from 'react'
import { parseApiError } from '../api/errors'
import { saveMyResume } from '../api/resume'
import FormField from './FormField'

// Aynı form özgeçmişi hem oluşturur hem günceller (backend'de tek PUT ucu)
export default function ResumeForm({ initial, onSaved }) {
  const [form, setForm] = useState({
    title: initial?.title ?? '',
    summary: initial?.summary ?? '',
    phone: initial?.phone ?? '',
    skills: initial?.skills ?? '',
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
      onSaved(await saveMyResume(form))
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
      <FormField
        name="title"
        label="Başlık"
        placeholder="ör. Backend Geliştirici"
        value={form.title}
        onChange={handleChange}
        error={fieldErrors.title}
      />
      <FormField
        name="summary"
        label="Özet"
        as="textarea"
        rows={4}
        value={form.summary}
        onChange={handleChange}
        error={fieldErrors.summary}
      />
      <FormField name="phone" label="Telefon" type="tel" value={form.phone} onChange={handleChange} error={fieldErrors.phone} />
      <FormField
        name="skills"
        label="Yetenekler (virgülle ayırın)"
        placeholder="ör. Java, Spring, SQL"
        value={form.skills}
        onChange={handleChange}
        error={fieldErrors.skills}
      />
      <button type="submit" className="btn btn-primary" disabled={submitting}>
        {submitting ? 'Kaydediliyor...' : 'Kaydet'}
      </button>
    </form>
  )
}
