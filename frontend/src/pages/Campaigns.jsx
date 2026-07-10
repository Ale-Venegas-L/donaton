import { useReducer, useEffect } from 'react'
import { campaigns } from '../services/api'
import CampaignForm from '../components/molecules/CampaignForm'
import CampaignCard from '../components/molecules/CampaignCard'
import AlertMessage from '../components/atoms/AlertMessage'

const initialState = {
  campaignList: [],
  loading: true,
  showForm: false,
  editingId: null,
  formData: {
    nombre: '',
    descripcion: '',
    fechaInicio: '',
    fechaFin: '',
    estado: 'PLANNED'
  },
  submitting: false,
  successMsg: '',
  errorMsg: '',
  deletingId: null
}

function campaignReducer(state, action) {
  switch (action.type) {
    case 'SET_CAMPAIGNS': return { ...state, campaignList: action.payload, loading: false }
    case 'SET_LOADING': return { ...state, loading: action.payload }
    case 'TOGGLE_FORM': return { ...state, showForm: !state.showForm, editingId: null, formData: initialState.formData }
    case 'SET_EDITING': return { ...state, editingId: action.id, formData: action.formData, showForm: true }
    case 'SET_FORM_DATA': return { ...state, formData: { ...state.formData, ...action.payload } }
    case 'SUBMITTING': return { ...state, submitting: action.payload }
    case 'SET_SUCCESS': return { ...state, successMsg: action.payload, errorMsg: '' }
    case 'SET_ERROR': return { ...state, errorMsg: action.payload, successMsg: '' }
    case 'SET_DELETING': return { ...state, deletingId: action.payload }
    case 'RESET_FORM': return { ...state, formData: initialState.formData, showForm: false, editingId: null }
    default: return state
  }
}

function Campaigns() {
  const [state, dispatch] = useReducer(campaignReducer, initialState)
  const { campaignList, loading, showForm, editingId, formData, submitting, successMsg, errorMsg, deletingId } = state

  const loadCampaigns = async () => {
    dispatch({ type: 'SET_LOADING', payload: true })
    try {
      const response = await campaigns.list()
      dispatch({ type: 'SET_CAMPAIGNS', payload: response.data })
    } catch (error) {
      console.error('Error loading campaigns:', error)
      dispatch({ type: 'SET_ERROR', payload: 'Error al cargar campañas' })
    }
  }

  useEffect(() => {
    const init = async () => {
      await loadCampaigns()
    }
    init()
  }, [])

  const handleEdit = (campaign) => {
    dispatch({
      type: 'SET_EDITING',
      id: campaign.id,
      formData: {
        nombre: campaign.nombre || '',
        descripcion: campaign.descripcion || '',
        fechaInicio: campaign.fechaInicio || '',
        fechaFin: campaign.fechaFin || '',
        estado: campaign.estado || 'PLANNED'
      }
    })
  }

  const handleSubmit = async (e) => {
    e.preventDefault()
    dispatch({ type: 'SUBMITTING', payload: true })
    try {
      if (editingId) {
        await campaigns.update(editingId, formData)
        dispatch({ type: 'SET_SUCCESS', payload: 'Campaña actualizada exitosamente' })
      } else {
        await campaigns.create(formData)
        dispatch({ type: 'SET_SUCCESS', payload: 'Campaña creada exitosamente' })
      }
      dispatch({ type: 'RESET_FORM' })
      await loadCampaigns()
    } catch (error) {
      console.error('Error saving campaign:', error)
      dispatch({ type: 'SET_ERROR', payload: error.response?.data?.error || 'Error al guardar la campaña' })
    } finally {
      dispatch({ type: 'SUBMITTING', payload: false })
    }
  }

  const handleDelete = async (id) => {
    if (!window.confirm('¿Está seguro de eliminar esta campaña?')) return
    dispatch({ type: 'SET_DELETING', payload: id })
    try {
      await campaigns.delete(id)
      dispatch({ type: 'SET_SUCCESS', payload: 'Campaña eliminada exitosamente' })
      dispatch({ type: 'SET_ERROR', payload: '' })
      await loadCampaigns()
    } catch (error) {
      console.error('Error deleting campaign:', error)
      dispatch({ type: 'SET_ERROR', payload: error.response?.data?.error || 'Error al eliminar la campaña' })
    } finally {
      dispatch({ type: 'SET_DELETING', payload: null })
    }
  }

  useEffect(() => {
    document.title = 'Campañas - Donaton'
  }, [])

  useEffect(() => {
    if (!successMsg) return
    const t = setTimeout(() => dispatch({ type: 'SET_SUCCESS', payload: '' }), 5000)
    return () => clearTimeout(t)
  }, [successMsg])

  useEffect(() => {
    if (!errorMsg) return
    const t = setTimeout(() => dispatch({ type: 'SET_ERROR', payload: '' }), 5000)
    return () => clearTimeout(t)
  }, [errorMsg])

  const handleFormChange = (fields) => {
    dispatch({ type: 'SET_FORM_DATA', payload: fields })
  }

  return (
    <div className="container py-4">
      <div className="d-flex justify-content-between align-items-center mb-4">
        <h1 className="fw-bold mb-0" style={{ color: 'var(--rojo)' }}>Campañas de Ayuda Humanitaria</h1>
        <button type="button" className="btn btn-primary" onClick={() => {
          if (showForm) {
            dispatch({ type: 'RESET_FORM' })
          } else {
            dispatch({ type: 'TOGGLE_FORM' })
          }
        }}>
          {showForm ? 'Cancelar' : 'Nueva Campaña'}
        </button>
      </div>

      <AlertMessage type="success" message={successMsg} onClose={() => dispatch({ type: 'SET_SUCCESS', payload: '' })} />
      <AlertMessage type="danger" message={errorMsg} onClose={() => dispatch({ type: 'SET_ERROR', payload: '' })} />

      {showForm && (
        <CampaignForm
          formData={formData}
          onChange={handleFormChange}
          onSubmit={handleSubmit}
          submitting={submitting}
          editingId={editingId}
          onCancel={() => dispatch({ type: 'RESET_FORM' })}
        />
      )}

      {loading ? (
        <div className="text-center py-4 text-muted">Cargando...</div>
      ) : campaignList.length === 0 ? (
        <div className="text-muted text-center py-4">No hay campañas registradas</div>
      ) : (
        <div className="row row-cols-1 row-cols-md-2 row-cols-lg-3 g-4">
          {campaignList.map((campaign) => (
            <div key={campaign.id} className="col">
              <CampaignCard
                campaign={campaign}
                onEdit={handleEdit}
                onDelete={handleDelete}
                deletingId={deletingId}
              />
            </div>
          ))}
        </div>
      )}
    </div>
  )
}

export default Campaigns

