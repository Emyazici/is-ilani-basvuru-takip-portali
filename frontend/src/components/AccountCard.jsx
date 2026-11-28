import { useEffect, useState } from 'react'
import { api } from '../api/client'
import { ROLE_LABELS } from '../roles'

// Hesap bilgisi korumalı uçtan (/me) okunur; süresi dolan token burada sessizce yenilenir
export default function AccountCard() {
  const [account, setAccount] = useState(null)

  useEffect(() => {
    api.get('/api/auth/me')
      .then((res) => setAccount(res.data.data))
      .catch(() => setAccount(null))
  }, [])

  if (!account) {
    return null
  }

  return (
    <div className="card" style={{ maxWidth: '24rem' }}>
      <div className="card-body">
        <h2 className="h5 card-title">Hesap bilgileri</h2>
        <p className="card-text mb-1">{account.fullName}</p>
        <p className="card-text mb-1 text-body-secondary">{account.email}</p>
        <span className="badge text-bg-secondary">{ROLE_LABELS[account.role]}</span>
      </div>
    </div>
  )
}
