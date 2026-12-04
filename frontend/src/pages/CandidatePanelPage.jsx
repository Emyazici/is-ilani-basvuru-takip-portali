import { useEffect, useState } from 'react'
import { Link } from 'react-router-dom'
import { parseApiError } from '../api/errors'
import { getMyResume } from '../api/resume'
import ExperienceList from '../components/ExperienceList'
import MyApplicationsTable from '../components/MyApplicationsTable'
import ResumeForm from '../components/ResumeForm'
import ResumeSummary from '../components/ResumeSummary'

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

  // Deneyim/eğitim eklemek ve başvurmak için önce özgeçmiş gerekir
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

  const experiences = resume.experiences.filter((item) => item.type === 'EXPERIENCE')
  const educations = resume.experiences.filter((item) => item.type === 'EDUCATION')

  return (
    <>
      <h1 className="mb-4">Aday paneli</h1>

      <MyApplicationsTable />

      <h2 className="h4 mb-2">Özgeçmişim</h2>
      <ResumeSummary
        resume={resume}
        action={
          <Link className="btn btn-sm btn-outline-primary" to="/candidate/resume">
            Özgeçmişi düzenle
          </Link>
        }
      />
      <ExperienceList title="Deneyim" type="EXPERIENCE" items={experiences} onDeleted={removeExperience} />
      <ExperienceList title="Eğitim" type="EDUCATION" items={educations} onDeleted={removeExperience} />
    </>
  )
}
