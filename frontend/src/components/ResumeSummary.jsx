// Özgeçmişin üst bölümü: başlık, telefon, özet, yetenek rozetleri.
// Aday panelinde düzenle butonuyla, işveren başvuru detayında salt okunur kullanılır.
export default function ResumeSummary({ resume, action }) {
  const skills = resume.skills ? resume.skills.split(',').map((s) => s.trim()).filter(Boolean) : []

  return (
    <section className="card mb-4">
      <div className="card-body">
        <div className="d-flex justify-content-between align-items-start">
          <div>
            <h2 className="h5 card-title mb-1">{resume.title}</h2>
            {resume.phone && <p className="text-body-secondary mb-1">{resume.phone}</p>}
          </div>
          {action}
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
  )
}
