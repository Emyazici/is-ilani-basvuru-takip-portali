import { Link, NavLink, useNavigate } from 'react-router-dom'
import { useAuth } from '../context/AuthContext'
import { PUBLIC_JOBS_URL } from '../publicPages'
import { ROLE_HOME, ROLE_LABELS } from '../roles'

export default function Navbar() {
  const { user, logout } = useAuth()
  const navigate = useNavigate()

  async function handleLogout() {
    await logout()
    navigate('/login')
  }

  return (
    <nav className="navbar navbar-expand navbar-dark bg-dark">
      <div className="container">
        <Link className="navbar-brand" to="/">
          İş Portalı
        </Link>

        {user ? (
          <div className="navbar-nav ms-auto align-items-center">
            <a className="nav-link" href={PUBLIC_JOBS_URL}>
              İlanlar
            </a>
            <NavLink className="nav-link" to="/remote-jobs">
              Uzaktan ilanlar
            </NavLink>
            <NavLink className="nav-link" to={ROLE_HOME[user.role]}>
              {ROLE_LABELS[user.role]} paneli
            </NavLink>
            <span className="navbar-text mx-3">{user.fullName}</span>
            <button type="button" className="btn btn-outline-light btn-sm" onClick={handleLogout}>
              Çıkış
            </button>
          </div>
        ) : (
          <div className="navbar-nav ms-auto">
            <a className="nav-link" href={PUBLIC_JOBS_URL}>
              İlanlar
            </a>
            <NavLink className="nav-link" to="/remote-jobs">
              Uzaktan ilanlar
            </NavLink>
            <NavLink className="nav-link" to="/login">
              Giriş
            </NavLink>
            <NavLink className="nav-link" to="/register">
              Kayıt ol
            </NavLink>
          </div>
        )}
      </div>
    </nav>
  )
}
