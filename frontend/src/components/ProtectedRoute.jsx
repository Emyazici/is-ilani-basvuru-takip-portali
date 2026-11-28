import { Navigate, Outlet, useLocation } from 'react-router-dom'
import { useAuth } from '../context/AuthContext'

// Yalnız arayüz içindir; asıl kontrol backend'de yapılır
export default function ProtectedRoute() {
  const { user } = useAuth()
  const location = useLocation()

  if (!user) {
    // Girişten sonra gelinen sayfaya dönebilmek için konum saklanır
    return <Navigate to="/login" replace state={{ from: location }} />
  }
  return <Outlet />
}
