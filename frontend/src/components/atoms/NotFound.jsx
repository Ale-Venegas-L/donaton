import { Link } from 'react-router'

export function NotFound() {
  return (
    <div className="text-center py-5">
      <h1 className="display-1 fw-bold" style={{ color: 'var(--rojo)' }}>404</h1>
      <p className="text-muted fs-5">Página no encontrada</p>
      <Link to="/" style={{ color: 'var(--azul)' }}>Volver al inicio</Link>
    </div>
  )
}

export default NotFound
