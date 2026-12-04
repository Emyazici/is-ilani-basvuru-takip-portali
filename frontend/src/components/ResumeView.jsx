import ExperienceItem from './ExperienceItem'
import ResumeSummary from './ResumeSummary'

// Salt okunur özgeçmiş (işveren başvuru detayı)
export default function ResumeView({ resume }) {
  const groups = [
    { title: 'Deneyim', items: resume.experiences.filter((item) => item.type === 'EXPERIENCE') },
    { title: 'Eğitim', items: resume.experiences.filter((item) => item.type === 'EDUCATION') },
  ]

  return (
    <>
      <ResumeSummary resume={resume} />
      {groups.map((group) => (
        <section key={group.title} className="mb-4">
          <h3 className="h5">{group.title}</h3>
          {group.items.length === 0 ? (
            <p className="text-body-secondary">Kayıt yok.</p>
          ) : (
            <ul className="list-group">
              {group.items.map((item) => (
                <ExperienceItem key={item.id} item={item} />
              ))}
            </ul>
          )}
        </section>
      ))}
    </>
  )
}
