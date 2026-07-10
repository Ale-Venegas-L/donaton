import { Navigate } from 'react-router'
import { useAuth } from '../../hooks/useAuth.jsx'

function hasRole(user, requiredRole) {
  if (!user?.roles?.length || !requiredRole) return false
  const normalizedRequiredRole = requiredRole.toLowerCase()
  return user.roles.some((role) => role?.toLowerCase() === normalizedRequiredRole)
}

export function ProtectedRoute({ children }) {
  const { user, loading } = useAuth()
  if (loading) return <div className="text-center py-4 text-muted">Cargando...</div>
  if (!user) return <Navigate to="/login" replace />
  return children
}

export function ProtectedRouteByRole({ children, requiredRole }) {
  const { user, loading } = useAuth()
  if (loading) return <div className="text-center py-4 text-muted">Cargando...</div>
  if (!user) return <Navigate to="/login" replace />
  if (!hasRole(user, requiredRole)) return <Navigate to="/" replace />
  return children
}

export function GuestRoute({ children }) {
  const { user, loading } = useAuth()
  if (loading) return <div className="text-center py-4 text-muted">Cargando...</div>
  if (user) return <Navigate to="/" replace />
  return children
}
