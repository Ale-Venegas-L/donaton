import { Link } from 'react-router'
import { useAuth } from '../../hooks/useAuth.jsx'

function hasRole(user, requiredRole) {
  if (!user?.roles?.length || !requiredRole) return false
  const normalizedRequiredRole = requiredRole.toLowerCase()
  return user.roles.some((role) => role?.toLowerCase() === normalizedRequiredRole)
}

export function Navbar() {
  const { user, logout } = useAuth()
  const canViewVolunteers = hasRole(user, 'admin')

  return (
    <nav className="navbar navbar-expand navbar-dark">
      <div className="container">
        <Link className="navbar-brand fw-bold" to="/">Donaton</Link>
        <div className="navbar-nav">
          <Link className="nav-link" to="/">Inicio</Link>
          <Link className="nav-link" to="/campaigns">Campañas</Link>
          <Link className="nav-link" to="/donations">Donaciones</Link>
          {canViewVolunteers && <Link className="nav-link" to="/volunteers">Voluntarios</Link>}
          {!user && <Link className="nav-link" to="/login">Iniciar Sesión</Link>}
          {!user && <Link className="nav-link" to="/register">Registro</Link>}
        </div>
        <div className="navbar-nav ms-auto align-items-center">
          {user && (
            <>
              <span className="text-light opacity-75 small me-2">{user.username}</span>
              <button onClick={logout} type="button" className="btn btn-outline-light btn-sm">Cerrar Sesión</button>
            </>
          )}
        </div>
      </div>
    </nav>
  )
}

export default Navbar
