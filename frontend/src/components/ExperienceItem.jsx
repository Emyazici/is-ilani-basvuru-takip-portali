import { formatMonth } from '../labels'

// Tek deneyim/eğitim kaydının görünümü; children sağ tarafta (ör. düzenle/sil butonları)
export default function ExperienceItem({ item, children }) {
  return (
    <li className="list-group-item">
      <div className="d-flex justify-content-between align-items-start">
        <div>
          <div className="fw-semibold">{item.title}</div>
          <div>{item.organization}</div>
          <div className="text-body-secondary small">
            {formatMonth(item.startDate)} – {item.endDate ? formatMonth(item.endDate) : 'Devam ediyor'}
          </div>
          {item.description && <p className="mb-0 mt-1" style={{ whiteSpace: 'pre-line' }}>{item.description}</p>}
        </div>
        {children && <div className="text-nowrap ms-3">{children}</div>}
      </div>
    </li>
  )
}
