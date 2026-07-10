package cl.duoc.controller;

import cl.duoc.model.CampaignModel;
import cl.duoc.model.CampaignStatus;
import cl.duoc.repository.CampaignRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class CampaignControllerE2E {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private CampaignRepository campaignRepository;

    @Autowired
    private ObjectMapper objectMapper;

    @BeforeEach
    void setUp() {
        campaignRepository.deleteAll();
    }

    private CampaignModel createCampaign(String nombre, String descripcion, CampaignStatus status) {
        CampaignModel campaign = new CampaignModel();
        campaign.setNombre(nombre);
        campaign.setDescripcion(descripcion);
        campaign.setEstado(status);
        return campaignRepository.save(campaign);
    }

    @Test
    void createCampaign_ShouldReturn201() throws Exception {
        CampaignModel campaign = new CampaignModel();
        campaign.setNombre("Campaña Solidaria");
        campaign.setDescripcion("Campaña para ayudar a la comunidad");
        campaign.setEstado(CampaignStatus.ACTIVE);

        mockMvc.perform(post("/campaigns")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(campaign)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.nombre").value("Campaña Solidaria"))
                .andExpect(jsonPath("$.descripcion").value("Campaña para ayudar a la comunidad"))
                .andExpect(jsonPath("$.estado").value("ACTIVE"))
                .andExpect(jsonPath("$.id").isNumber());
    }

    @Test
    void createCampaign_WithExplicitPlannedStatus_ShouldReturn201() throws Exception {
        CampaignModel campaign = new CampaignModel();
        campaign.setNombre("Campaña Planificada");
        campaign.setDescripcion("Campaña con estado PLANNED explícito");
        campaign.setEstado(CampaignStatus.PLANNED);

        mockMvc.perform(post("/campaigns")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(campaign)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.estado").value("PLANNED"));
    }

    @Test
    void createCampaign_WithBlankName_ShouldReturn400() throws Exception {
        CampaignModel campaign = new CampaignModel();
        campaign.setNombre("");
        campaign.setDescripcion("Descripción válida");
        campaign.setEstado(CampaignStatus.ACTIVE);

        mockMvc.perform(post("/campaigns")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(campaign)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void createCampaign_WithBlankDescription_ShouldReturn400() throws Exception {
        CampaignModel campaign = new CampaignModel();
        campaign.setNombre("Nombre Válido");
        campaign.setDescripcion("");
        campaign.setEstado(CampaignStatus.ACTIVE);

        mockMvc.perform(post("/campaigns")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(campaign)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void createCampaign_WithNullEstado_ShouldReturn400() throws Exception {
        CampaignModel campaign = new CampaignModel();
        campaign.setNombre("Sin Estado");
        campaign.setDescripcion("Descripción");

        mockMvc.perform(post("/campaigns")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(campaign)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void getAllCampaigns_ShouldReturn200() throws Exception {
        createCampaign("Campaña 1", "Desc 1", CampaignStatus.ACTIVE);
        createCampaign("Campaña 2", "Desc 2", CampaignStatus.PLANNED);

        mockMvc.perform(get("/campaigns"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].nombre").value("Campaña 1"))
                .andExpect(jsonPath("$[1].nombre").value("Campaña 2"));
    }

    @Test
    void getAllCampaigns_WhenEmpty_ShouldReturn200WithEmptyList() throws Exception {
        mockMvc.perform(get("/campaigns"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));
    }

    @Test
    void getCampaignById_WhenExists_ShouldReturn200() throws Exception {
        CampaignModel saved = createCampaign("Campaña Test", "Desc", CampaignStatus.ACTIVE);

        mockMvc.perform(get("/campaigns/{id}", saved.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nombre").value("Campaña Test"))
                .andExpect(jsonPath("$.id").value(saved.getId()));
    }

    @Test
    void getCampaignById_WhenNotExists_ShouldReturn404() throws Exception {
        mockMvc.perform(get("/campaigns/{id}", 999))
                .andExpect(status().isNotFound());
    }

    @Test
    void updateCampaign_WhenExists_ShouldReturn200() throws Exception {
        CampaignModel saved = createCampaign("Original", "Desc Original", CampaignStatus.PLANNED);

        CampaignModel updated = new CampaignModel();
        updated.setNombre("Actualizada");
        updated.setDescripcion("Desc Actualizada");
        updated.setEstado(CampaignStatus.ACTIVE);

        mockMvc.perform(put("/campaigns/{id}", saved.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updated)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nombre").value("Actualizada"))
                .andExpect(jsonPath("$.descripcion").value("Desc Actualizada"))
                .andExpect(jsonPath("$.estado").value("ACTIVE"));
    }

    @Test
    void updateCampaign_WhenNotExists_ShouldReturn404() throws Exception {
        CampaignModel updated = new CampaignModel();
        updated.setNombre("No Existe");
        updated.setDescripcion("Desc");
        updated.setEstado(CampaignStatus.ACTIVE);

        mockMvc.perform(put("/campaigns/{id}", 999)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updated)))
                .andExpect(status().isNotFound());
    }

    @Test
    void changeStatus_WhenExists_ShouldReturn200() throws Exception {
        CampaignModel saved = createCampaign("Para Cambiar", "Desc", CampaignStatus.PLANNED);

        mockMvc.perform(put("/campaigns/{id}/status", saved.getId())
                        .param("status", "ACTIVE"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.estado").value("ACTIVE"));
    }

    @Test
    void changeStatus_WhenNotExists_ShouldReturn404() throws Exception {
        mockMvc.perform(put("/campaigns/{id}/status", 999)
                        .param("status", "ACTIVE"))
                .andExpect(status().isNotFound());
    }

    @Test
    void changeStatus_AllStatuses_ShouldWork() throws Exception {
        CampaignModel saved = createCampaign("Test Status", "Desc", CampaignStatus.PLANNED);

        mockMvc.perform(put("/campaigns/{id}/status", saved.getId())
                        .param("status", "ACTIVE"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.estado").value("ACTIVE"));

        mockMvc.perform(put("/campaigns/{id}/status", saved.getId())
                        .param("status", "COMPLETED"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.estado").value("COMPLETED"));

        mockMvc.perform(put("/campaigns/{id}/status", saved.getId())
                        .param("status", "CANCELLED"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.estado").value("CANCELLED"));
    }

    @Test
    void canReceiveDonations_WhenActive_ShouldReturnTrue() throws Exception {
        CampaignModel saved = createCampaign("Activa", "Desc", CampaignStatus.ACTIVE);

        mockMvc.perform(get("/campaigns/{id}/can-donate", saved.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").value(true));
    }

    @Test
    void canReceiveDonations_WhenPlanned_ShouldReturnFalse() throws Exception {
        CampaignModel saved = createCampaign("Planificada", "Desc", CampaignStatus.PLANNED);

        mockMvc.perform(get("/campaigns/{id}/can-donate", saved.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").value(false));
    }

    @Test
    void canReceiveDonations_WhenCompleted_ShouldReturnFalse() throws Exception {
        CampaignModel saved = createCampaign("Completada", "Desc", CampaignStatus.COMPLETED);

        mockMvc.perform(get("/campaigns/{id}/can-donate", saved.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").value(false));
    }

    @Test
    void deleteCampaign_WhenExists_ShouldReturn204() throws Exception {
        CampaignModel saved = createCampaign("Para Eliminar", "Desc", CampaignStatus.ACTIVE);

        mockMvc.perform(delete("/campaigns/{id}", saved.getId()))
                .andExpect(status().isNoContent());
    }

    @Test
    void deleteCampaign_WhenNotExists_ShouldReturn404() throws Exception {
        mockMvc.perform(delete("/campaigns/{id}", 999))
                .andExpect(status().isNotFound());
    }

    @Test
    void deleteCampaign_ShouldActuallyRemove() throws Exception {
        CampaignModel saved = createCampaign("Borrada", "Desc", CampaignStatus.ACTIVE);
        Long id = saved.getId();

        mockMvc.perform(delete("/campaigns/{id}", id))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/campaigns/{id}", id))
                .andExpect(status().isNotFound());
    }

    @Test
    void getCampaignsByStatus_ShouldReturn200() throws Exception {
        createCampaign("Activa 1", "Desc", CampaignStatus.ACTIVE);
        createCampaign("Activa 2", "Desc", CampaignStatus.ACTIVE);
        createCampaign("Planificada", "Desc", CampaignStatus.PLANNED);

        mockMvc.perform(get("/campaigns/status/{status}", "ACTIVE"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)));
    }

    @Test
    void getCampaignsByStatus_WhenNoMatch_ShouldReturnEmptyList() throws Exception {
        createCampaign("Activa", "Desc", CampaignStatus.ACTIVE);

        mockMvc.perform(get("/campaigns/status/{status}", "COMPLETED"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));
    }

    @Test
    void getCampaignCount_ShouldReturn200() throws Exception {
        createCampaign("C1", "Desc", CampaignStatus.ACTIVE);
        createCampaign("C2", "Desc", CampaignStatus.PLANNED);

        mockMvc.perform(get("/campaigns/count"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").value(2));
    }

    @Test
    void getActiveCampaignCount_ShouldReturn200() throws Exception {
        createCampaign("Activa", "Desc", CampaignStatus.ACTIVE);
        createCampaign("Inactiva", "Desc", CampaignStatus.PLANNED);

        mockMvc.perform(get("/campaigns/active/count"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").value(1));
    }

    @Test
    void fullCrudLifecycle_ShouldWorkEndToEnd() throws Exception {
        // Create
        CampaignModel campaign = new CampaignModel();
        campaign.setNombre("Lifecycle Test");
        campaign.setDescripcion("Testing full lifecycle");
        campaign.setEstado(CampaignStatus.PLANNED);

        String createResponse = mockMvc.perform(post("/campaigns")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(campaign)))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();

        Long id = objectMapper.readTree(createResponse).get("id").asLong();

        // Read
        mockMvc.perform(get("/campaigns/{id}", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nombre").value("Lifecycle Test"));

        // Update
        campaign.setNombre("Updated Lifecycle");
        mockMvc.perform(put("/campaigns/{id}", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(campaign)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nombre").value("Updated Lifecycle"));

        // Change status
        mockMvc.perform(put("/campaigns/{id}/status", id)
                        .param("status", "ACTIVE"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.estado").value("ACTIVE"));

        // Can donate
        mockMvc.perform(get("/campaigns/{id}/can-donate", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").value(true));

        // Delete
        mockMvc.perform(delete("/campaigns/{id}", id))
                .andExpect(status().isNoContent());

        // Verify deleted
        mockMvc.perform(get("/campaigns/{id}", id))
                .andExpect(status().isNotFound());
    }
}
