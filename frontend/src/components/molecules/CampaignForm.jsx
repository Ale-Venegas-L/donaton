function CampaignForm({ formData, onChange, onSubmit, submitting, editingId, onCancel }) {
  return (
    <div className="card shadow-sm mb-4">
      <div className="card-body">
        <h5 className="card-title">{editingId ? 'Editar Campaña' : 'Crear Nueva Campaña'}</h5>
        <form onSubmit={onSubmit}>
          <div className="mb-3">
            <label className="form-label" htmlFor="campaign-nombre">Nombre:</label>
            <input
              id="campaign-nombre"
              type="text"
              className="form-control"
              value={formData.nombre}
              onChange={(e) => onChange({ nombre: e.target.value })}
              required
              maxLength={100}
            />
          </div>
          <div className="mb-3">
            <label className="form-label" htmlFor="campaign-descripcion">Descripción:</label>
            <textarea
              id="campaign-descripcion"
              className="form-control"
              value={formData.descripcion}
              onChange={(e) => onChange({ descripcion: e.target.value })}
              required
              maxLength={500}
            />
          </div>
          <div className="row g-3">
            <div className="col-md-6">
              <label className="form-label" htmlFor="campaign-fecha-inicio">Fecha Inicio:</label>
              <input
                id="campaign-fecha-inicio"
                type="date"
                className="form-control"
                value={formData.fechaInicio}
                onChange={(e) => onChange({ fechaInicio: e.target.value })}
                required
              />
            </div>
            <div className="col-md-6">
              <label className="form-label" htmlFor="campaign-fecha-fin">Fecha Fin:</label>
              <input
                id="campaign-fecha-fin"
                type="date"
                className="form-control"
                value={formData.fechaFin}
                onChange={(e) => onChange({ fechaFin: e.target.value })}
                required
              />
            </div>
          </div>
          <div className="mb-3">
            <label className="form-label" htmlFor="campaign-estado">Estado:</label>
            <select
              id="campaign-estado"
              className="form-select"
              value={formData.estado}
              onChange={(e) => onChange({ estado: e.target.value })}
            >
              <option value="PLANNED">Planificada</option>
              <option value="ACTIVE">Activa</option>
              <option value="COMPLETED">Completada</option>
            </select>
          </div>
          <div className="d-flex gap-2">
            <button type="submit" className="btn btn-primary" disabled={submitting}>
              {submitting ? 'Guardando...' : editingId ? 'Guardar Cambios' : 'Crear Campaña'}
            </button>
            {editingId && (
              <button type="button" className="btn btn-secondary" onClick={onCancel}>
                Cancelar
              </button>
            )}
          </div>
        </form>
      </div>
    </div>
  )
}

export default CampaignForm
