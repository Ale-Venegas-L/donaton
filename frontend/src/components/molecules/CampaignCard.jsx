import { formatDate } from '../../utils/format'

const getStatusClass = (status) => {
  switch (status) {
    case 'ACTIVE': return 'status-active'
    case 'PLANNED': return 'status-pending'
    case 'COMPLETED': return 'status-completed'
    default: return 'status-pending'
  }
}

const getStatusLabel = (status) => {
  switch (status) {
    case 'ACTIVE': return 'Activa'
    case 'PLANNED': return 'Planificada'
    case 'COMPLETED': return 'Completada'
    default: return status
  }
}

function CampaignCard({ campaign, onEdit, onDelete, deletingId }) {
  return (
    <div className="card h-100 shadow-sm">
      <div className="card-body pb-2">
        <h5 className="card-title">{campaign.nombre}</h5>
        <p className="card-text text-muted">{campaign.descripcion}</p>
        <div className="d-flex justify-content-between align-items-center mt-3">
          <span className={`status ${getStatusClass(campaign.estado)}`}>
            {getStatusLabel(campaign.estado)}
          </span>
          <small className="text-muted">
            {formatDate(campaign.fechaInicio)} - {formatDate(campaign.fechaFin)}
          </small>
        </div>
      </div>
      <div className="card-footer bg-white border-top-0 d-flex gap-2 justify-content-end pt-0">
        <button
          type="button"
          className="btn btn-sm btn-success"
          onClick={() => onEdit(campaign)}
          title="Editar"
          aria-label="Editar campaña"
        >
          <i className="bi bi-pencil"></i>
        </button>
        <button
          type="button"
          className="btn btn-sm btn-outline-danger"
          onClick={() => onDelete(campaign.id)}
          disabled={deletingId === campaign.id}
          title="Eliminar"
          aria-label="Eliminar campaña"
        >
          {deletingId === campaign.id ? '...' : <i className="bi bi-trash"></i>}
        </button>
      </div>
    </div>
  )
}

export default CampaignCard
