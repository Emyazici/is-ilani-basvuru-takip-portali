import { useCallback, useEffect, useState } from 'react'
import { getAdminStats } from '../api/admin'
import { parseApiError } from '../api/errors'
import AccountCard from '../components/AccountCard'
import AdminJobsTable from '../components/AdminJobsTable'
import AdminUsersTable from '../components/AdminUsersTable'

const TABS = [
  { key: 'users', label: 'Kullanıcılar' },
  { key: 'jobs', label: 'İlanlar' },
]

export default function AdminPanelPage() {
  const [stats, setStats] = useState(null)
  const [statsError, setStatsError] = useState(null)
  const [tab, setTab] = useState('users')

  // İlan kapatılınca açık/kapalı sayıları değişir; özet yeniden yüklenir
  const loadStats = useCallback(() => {
    getAdminStats()
      .then(setStats)
      .catch((err) => setStatsError(parseApiError(err).message))
  }, [])

  useEffect(() => {
    loadStats()
  }, [loadStats])

  return (
    <>
      <h1 className="mb-4">Yönetici paneli</h1>

      {statsError && <div className="alert alert-danger">{statsError}</div>}
      {stats && (
        <div className="row g-3 mb-4">
          <StatCard label="Aday" value={stats.candidates} />
          <StatCard label="İşveren" value={stats.employers} />
          <StatCard label="Açık ilan" value={stats.openJobs} />
          <StatCard label="Kapalı ilan" value={stats.closedJobs} />
          <StatCard label="Başvuru" value={stats.applications} />
        </div>
      )}

      <ul className="nav nav-tabs mb-3">
        {TABS.map((item) => (
          <li className="nav-item" key={item.key}>
            <button
              type="button"
              className={`nav-link ${tab === item.key ? 'active' : ''}`}
              onClick={() => setTab(item.key)}
            >
              {item.label}
            </button>
          </li>
        ))}
      </ul>

      {tab === 'users' ? <AdminUsersTable /> : <AdminJobsTable onJobClosed={loadStats} />}

      <div className="mt-4">
        <AccountCard />
      </div>
    </>
  )
}

function StatCard({ label, value }) {
  return (
    <div className="col-6 col-md">
      <div className="card text-center h-100">
        <div className="card-body">
          <div className="fs-3 fw-semibold">{value}</div>
          <div className="text-body-secondary small">{label}</div>
        </div>
      </div>
    </div>
  )
}
