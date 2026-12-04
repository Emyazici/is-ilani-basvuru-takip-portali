import { useEffect, useState } from 'react'
import { Link } from 'react-router-dom'
import { parseApiError } from '../api/errors'
import { getMyResume } from '../api/resume'
import ExperienceList from '../components/ExperienceList'
import ResumeForm from '../components/ResumeForm'

export default function CandidatePanelPage() {
  // undefined: yükleniyor, null: özgeçmiş yok
  const [resume, setResume] = useState(undefined)
  const [error, setError] = useState(null)

  useEffect(() => {
    getMyResume()
      .then(setResume)
      .catch((err) => setError(parseApiError(err).message))
  }, [])

  function removeExperience(id) {
    setResume((current) => ({
      ...current,
      experiences: current.experiences.filter((item) => item.id !== id),
    }))
  }

  if (error) {
    return <div className="alert alert-danger">{error}</div>
  }
  if (resume === undefined) {
    return <p>Yükleniyor...</p>
  }

  // Deneyim ve eğitim eklemeden önce özgeçmiş gerekir
  if (resume === null) {
    return (
      <>
        <h1 className="mb-3">Aday paneli</h1>
        <div className="alert alert-info">Başlamak için özgeçmişinizi oluşturun.</div>
        <div style={{ maxWidth: '40rem' }}>
          <ResumeForm initial={null} onSaved={setResume} />
        </div>
      </>
    )
  }

  const skills = resume.skills ? resume.skills.split(',').map((s) => s.trim()).filter(Boolean) : []
  const experiences = resume.experiences.filter((item) => item.type === 'EXPERIENCE')
  const educations = resume.experiences.filter((item) => item.type === 'EDUCATION')

  return (
    <>
      <h1 className="mb-4">Aday paneli</h1>

      <section className="card mb-4">
        <div className="card-body">
          <div className="d-flex justify-content-between align-items-start">
            <div>
              <h2 className="h5 card-title mb-1">{resume.title}</h2>
              {resume.phone && <p className="text-body-secondary mb-1">{resume.phone}</p>}
            </div>
            <Link className="btn btn-sm btn-outline-primary" to="/candidate/resume">
              Özgeçmişi düzenle
            </Link>
          </div>
          {resume.summary && <p className="mt-2 mb-2" style={{ whiteSpace: 'pre-line' }}>{resume.summary}</p>}
          {skills.length > 0 && (
            <div className="d-flex flex-wrap gap-1 mt-2">
              {skills.map((skill) => (
                <span key={skill} className="badge text-bg-primary">{skill}</span>
              ))}
            </div>
          )}
        </div>
      </section>

      <ExperienceList title="Deneyim" type="EXPERIENCE" items={experiences} onDeleted={removeExperience} />
      <ExperienceList title="Eğitim" type="EDUCATION" items={educations} onDeleted={removeExperience} />
    </>
  )
}
