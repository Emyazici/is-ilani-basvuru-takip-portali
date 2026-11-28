import { useState } from 'react'
import { Link, Navigate, useLocation } from 'react-router-dom'
import { parseApiError } from '../api/errors'
import { useAuth } from '../context/AuthContext'
import { ROLE_HOME } from '../roles'

export default function LoginPage() {
  const { user, login } = useAuth()
  const location = useLocation()

  const [form, setForm] = useState({ email: location.state?.email ?? '', password: '' })
  const [error, setError] = useState(null)
  const [fieldErrors, setFieldErrors] = useState({})
  const [submitting, setSubmitting] = useState(false)

  // Korumalı bir sayfadan gelindiyse (ör. ilan detayındaki "Başvur") girişten sonra oraya dönülür
  const from = location.state?.from
  const redirectTo = (role) => (from ? from.pathname + from.search : ROLE_HOME[role])

  // login() kullanıcıyı state'e yazınca sayfa yeniden çizilir ve yönlendirme burada olur
  if (user) {
    return <Navigate to={redirectTo(user.role)} replace />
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
      await login(form.email, form.password)
    } catch (err) {
      const parsed = parseApiError(err)
      setError(parsed.message)
      setFieldErrors(parsed.fieldErrors)
    } finally {
      setSubmitting(false)
    }
  }

  return (
    <div className="row justify-content-center">
      <div className="col-md-6 col-lg-4">
        <h1 className="h3 mb-3">Giriş yap</h1>

        {location.state?.registered && !error && (
          <div className="alert alert-success">Kayıt başarılı, şimdi giriş yapabilirsiniz.</div>
        )}
        {error && <div className="alert alert-danger">{error}</div>}

        <form onSubmit={handleSubmit} noValidate>
          <div className="mb-3">
            <label htmlFor="email" className="form-label">E-posta</label>
            <input
              id="email"
              name="email"
              type="email"
              className={`form-control ${fieldErrors.email ? 'is-invalid' : ''}`}
              value={form.email}
              onChange={handleChange}
              autoComplete="email"
            />
            <div className="invalid-feedback">{fieldErrors.email}</div>
          </div>
          <div className="mb-3">
            <label htmlFor="password" className="form-label">Şifre</label>
            <input
              id="password"
              name="password"
              type="password"
              className={`form-control ${fieldErrors.password ? 'is-invalid' : ''}`}
              value={form.password}
              onChange={handleChange}
              autoComplete="current-password"
            />
            <div className="invalid-feedback">{fieldErrors.password}</div>
          </div>
          <button type="submit" className="btn btn-primary w-100" disabled={submitting}>
            {submitting ? 'Giriş yapılıyor...' : 'Giriş yap'}
          </button>
        </form>

        <p className="mt-3 text-center">
          Hesabınız yok mu? <Link to="/register">Kayıt olun</Link>
        </p>
      </div>
    </div>
  )
}
