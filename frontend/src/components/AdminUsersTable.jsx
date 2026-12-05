import { useEffect, useState } from 'react'
import { getAdminUsers, setUserEnabled } from '../api/admin'
import { parseApiError } from '../api/errors'
import { formatDate } from '../labels'
import { ROLE_LABELS } from '../roles'

// Yönetici: kullanıcı listesi, rol filtresi (istemcide), engelleme
export default function AdminUsersTable() {
  const [users, setUsers] = useState(undefined)
  const [roleFilter, setRoleFilter] = useState('')
  const [error, setError] = useState(null)
  const [busyId, setBusyId] = useState(null)

  useEffect(() => {
    getAdminUsers()
      .then(setUsers)
      .catch((err) => setError(parseApiError(err).message))
  }, [])

  async function toggle(user) {
    const enable = !user.enabled
    const question = enable
      ? `${user.fullName} kullanıcısının engeli kaldırılsın mı?`
      : `${user.fullName} engellensin mi? Giriş yapamaz, oturumu en geç 15 dakika içinde kapanır.`
    if (!window.confirm(question)) {
      return
    }
    setBusyId(user.id)
    setError(null)
    try {
      const updated = await setUserEnabled(user.id, enable)
      setUsers((current) => current.map((item) => (item.id === updated.id ? updated : item)))
    } catch (err) {
      setError(parseApiError(err).message)
    } finally {
      setBusyId(null)
    }
  }

  if (users === undefined) {
    return error ? <div className="alert alert-danger">{error}</div> : <p>Yükleniyor...</p>
  }

  const visible = roleFilter ? users.filter((user) => user.role === roleFilter) : users

  return (
    <>
      {error && <div className="alert alert-danger">{error}</div>}
      <div className="d-flex align-items-center gap-2 mb-3">
        <label htmlFor="roleFilter" className="form-label mb-0">
          Rol
        </label>
        <select
          id="roleFilter"
          className="form-select form-select-sm w-auto"
          value={roleFilter}
          onChange={(e) => setRoleFilter(e.target.value)}
        >
          <option value="">Tümü</option>
          {Object.entries(ROLE_LABELS).map(([value, label]) => (
            <option key={value} value={value}>
              {label}
            </option>
          ))}
        </select>
        <span className="text-body-secondary small">{visible.length} kullanıcı</span>
      </div>

      <div className="table-responsive">
        <table className="table align-middle">
          <thead>
            <tr>
              <th>Ad soyad</th>
              <th>E-posta</th>
              <th>Rol</th>
              <th>Durum</th>
              <th>Kayıt</th>
              <th className="text-end"></th>
            </tr>
          </thead>
          <tbody>
            {visible.map((user) => (
              <tr key={user.id}>
                <td>{user.fullName}</td>
                <td>{user.email}</td>
                <td>{ROLE_LABELS[user.role]}</td>
                <td>
                  <span className={`badge ${user.enabled ? 'text-bg-success' : 'text-bg-danger'}`}>
                    {user.enabled ? 'Aktif' : 'Engelli'}
                  </span>
                </td>
                <td>{formatDate(user.createdAt)}</td>
                <td className="text-end text-nowrap">
                  {/* Yönetici hesapları engellenemez (backend de 400 döner) */}
                  {user.role !== 'ADMIN' && (
                    <button
                      type="button"
                      className={`btn btn-sm ${user.enabled ? 'btn-outline-danger' : 'btn-outline-success'}`}
                      disabled={busyId === user.id}
                      onClick={() => toggle(user)}
                    >
                      {user.enabled ? 'Engelle' : 'Engeli kaldır'}
                    </button>
                  )}
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>
    </>
  )
}
