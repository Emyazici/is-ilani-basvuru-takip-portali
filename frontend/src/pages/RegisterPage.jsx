import { useState } from 'react'
import { Link, Navigate, useNavigate } from 'react-router-dom'
import { registerRequest } from '../api/auth'
import { parseApiError } from '../api/errors'
import { useAuth } from '../context/AuthContext'
import { ROLE_HOME } from '../roles'

const initialForm = { fullName: '', email: '', password: '', role: 'CANDIDATE' }

export default function RegisterPage() {
  const { user } = useAuth()
  const navigate = useNavigate()

  const [form, setForm] = useState(initialForm)
  const [error, setError] = useState(null)
  const [fieldErrors, setFieldErrors] = useState({})
  const [submitting, setSubmitting] = useState(false)

  if (user) {
    return <Navigate to={ROLE_HOME[user.role]} replace />
  }

  function handleChange(e) {
    setForm({ ...form, [e.target.name]: e.target.value })
  }

  async function handleSubmit(e) {
    e.preventDefault()
    setSubmitting(true)
    setError(null)
    setFieldErrors({})
    try {
      const created = await registerRequest(form)
      // Otomatik giriş yok; giriş sayfasına e-posta dolu gider
      navigate('/login', { state: { registered: true, email: created.email } })
    } catch (err) {
      const parsed = parseApiError(err)
      setError(parsed.message)
      setFieldErrors(parsed.fieldErrors)
    } finally {
      setSubmitting(false)
    }
  }

  function inputClass(field) {
    return `form-control ${fieldErrors[field] ? 'is-invalid' : ''}`
  }

  return (
    <div className="row justify-content-center">
      <div className="col-md-6 col-lg-5">
        <h1 className="h3 mb-3">Kayıt ol</h1>

        {error && <div className="alert alert-danger">{error}</div>}

        <form onSubmit={handleSubmit} noValidate>
          <div className="mb-3">
            <label htmlFor="fullName" className="form-label">Ad soyad</label>
            <input id="fullName" name="fullName" className={inputClass('fullName')}
              value={form.fullName} onChange={handleChange} autoComplete="name" />
            <div className="invalid-feedback">{fieldErrors.fullName}</div>
          </div>
          <div className="mb-3">
            <label htmlFor="email" className="form-label">E-posta</label>
            <input id="email" name="email" type="email" className={inputClass('email')}
              value={form.email} onChange={handleChange} autoComplete="email" />
            <div className="invalid-feedback">{fieldErrors.email}</div>
          </div>
          <div className="mb-3">
            <label htmlFor="password" className="form-label">Şifre</label>
            <input id="password" name="password" type="password" className={inputClass('password')}
              value={form.password} onChange={handleChange} autoComplete="new-password" />
            <div className="form-text">En az 8 karakter.</div>
            <div className="invalid-feedback">{fieldErrors.password}</div>
          </div>
          <div className="mb-3">
            <label htmlFor="role" className="form-label">Hesap türü</label>
            <select id="role" name="role" className={`form-select ${fieldErrors.role ? 'is-invalid' : ''}`}
              value={form.role} onChange={handleChange}>
              <option value="CANDIDATE">Aday (iş arıyorum)</option>
              <option value="EMPLOYER">İşveren (ilan veriyorum)</option>
            </select>
            <div className="invalid-feedback">{fieldErrors.role}</div>
          </div>
          <button type="submit" className="btn btn-primary w-100" disabled={submitting}>
            {submitting ? 'Kaydediliyor...' : 'Kayıt ol'}
          </button>
        </form>

        <p className="mt-3 text-center">
          Zaten hesabınız var mı? <Link to="/login">Giriş yapın</Link>
        </p>
      </div>
    </div>
  )
}
