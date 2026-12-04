import { APPLICATION_STATUS_BADGES, APPLICATION_STATUS_LABELS } from '../labels'

export default function StatusBadge({ status }) {
  return <span className={`badge ${APPLICATION_STATUS_BADGES[status]}`}>{APPLICATION_STATUS_LABELS[status]}</span>
}
