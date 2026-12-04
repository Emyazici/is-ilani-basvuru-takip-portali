import { useState } from 'react'
import { Link } from 'react-router-dom'
import { parseApiError } from '../api/errors'
import { deleteExperience } from '../api/resume'
import { formatMonth } from '../labels'

// Bir türün (deneyim veya eğitim) kayıtları; silme sonrası liste üst bileşende güncellenir
export default function ExperienceList({ title, type, items, onDeleted }) {
  const [error, setError] = useState(null)
  const [busyId, setBusyId] = useState(null)

  async function remove(item) {
    if (!window.confirm(`"${item.title}" kaydı silinsin mi?`)) {
      return
    }
    setBusyId(item.id)
    setError(null)
    try {
      await deleteExperience(item.id)
      onDeleted(item.id)
    } catch (err) {
      setError(parseApiError(err).message)
    } finally {
      setBusyId(null)
    }
  }

  return (
    <section className="mb-4">
      <div className="d-flex justify-content-between align-items-center mb-2">
        <h2 className="h4 mb-0">{title}</h2>
        <Link className="btn btn-sm btn-primary" to={`/candidate/experiences/new?type=${type}`}>
          Ekle
        </Link>
      </div>
      {error && <div className="alert alert-danger">{error}</div>}
      {items.length === 0 && <p className="text-body-secondary">Henüz kayıt yok.</p>}
      <ul className="list-group">
        {items.map((item) => (
          <li key={item.id} className="list-group-item">
            <div className="d-flex justify-content-between align-items-start">
              <div>
                <div className="fw-semibold">{item.title}</div>
                <div>{item.organization}</div>
                <div className="text-body-secondary small">
                  {formatMonth(item.startDate)} – {item.endDate ? formatMonth(item.endDate) : 'Devam ediyor'}
                </div>
                {item.description && <p className="mb-0 mt-1" style={{ whiteSpace: 'pre-line' }}>{item.description}</p>}
              </div>
              <div className="text-nowrap ms-3">
                <Link className="btn btn-sm btn-outline-primary me-1" to={`/candidate/experiences/${item.id}/edit`}>
                  Düzenle
                </Link>
                <button
                  type="button"
                  className="btn btn-sm btn-outline-danger"
                  disabled={busyId === item.id}
                  onClick={() => remove(item)}
                >
                  Sil
                </button>
              </div>
            </div>
          </li>
        ))}
      </ul>
    </section>
  )
}
