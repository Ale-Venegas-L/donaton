export function AlertMessage({ type, message, onClose }) {
  if (!message) return null
  return (
    <div className={`alert alert-${type} alert-dismissible py-2 fade show`}>
      {message}
      {onClose && (
        <button type="button" className="btn-close" onClick={onClose} aria-label="Cerrar mensaje" />
      )}
    </div>
  )
}

export default AlertMessage
