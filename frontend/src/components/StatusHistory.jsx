import { APPLICATION_STATUS_LABELS, formatDateTime } from '../labels'
import StatusBadge from './StatusBadge'

// Başvurunun aşama geçmişi, eskiden yeniye; ilk satır başvuru anıdır
export default function StatusHistory({ history }) {
  return (
    <ol className="list-group list-group-numbered">
      {history.map((item, index) => (
        <li key={index} className="list-group-item d-flex justify-content-between align-items-start">
          <div className="ms-2 me-auto">
            <div>
              {item.oldStatus ? (
                <>
                  {APPLICATION_STATUS_LABELS[item.oldStatus]} → <StatusBadge status={item.newStatus} />
                </>
              ) : (
                <>
                  <StatusBadge status={item.newStatus} /> Başvuru yapıldı
                </>
              )}
            </div>
            <div className="small text-body-secondary">{item.changedByName}</div>
          </div>
          <span className="small text-body-secondary text-nowrap">{formatDateTime(item.changedAt)}</span>
        </li>
      ))}
    </ol>
  )
}
