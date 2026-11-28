import { Navigate, Outlet } from 'react-router-dom'
import { useAuth } from '../context/AuthContext'
import { ROLE_HOME } from '../roles'

// ProtectedRoute içinde kullanılır; rolü uymayan kullanıcı kendi paneline gider
export default function RoleBasedRoute({ roles }) {
  const { user } = useAuth()

  if (!roles.includes(user.role)) {
    return <Navigate to={ROLE_HOME[user.role]} replace />
  }
  return <Outlet />
}
