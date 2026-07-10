package cl.duoc.controller;

import cl.duoc.dto.DonationUpdateRequest;
import cl.duoc.facade.CampaignFacade;
import cl.duoc.model.CampaignModel;
import cl.duoc.model.CampaignStatus;
import cl.duoc.model.Donation;
import cl.duoc.repo.DonationRepo;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.util.Optional;

import static org.hamcrest.Matchers.*;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class DonationControllerE2E {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private DonationRepo donationRepo;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private CampaignFacade campaignFacade;

    private CampaignModel activeCampaign;

    @BeforeEach
    void setUp() {
        donationRepo.deleteAll();

        activeCampaign = new CampaignModel();
        activeCampaign.setId(1L);
        activeCampaign.setNombre("Campaña Activa");
        activeCampaign.setDescripcion("Descripción");
        activeCampaign.setEstado(CampaignStatus.ACTIVE);
    }

    private String monetaryJson(Long campaignId, String donorName, String description, Double amount, String currency) throws Exception {
        return objectMapper.createObjectNode()
                .put("campaignId", campaignId)
                .put("type", "MONETARY")
                .put("donorName", donorName)
                .put("description", description)
                .put("amount", amount)
                .put("currency", currency)
                .toString();
    }

    private String objectJson(Long campaignId, String donorName, String description,
                              String objectName, String category, Double estimatedValue, Integer quantity) throws Exception {
        return objectMapper.createObjectNode()
                .put("campaignId", campaignId)
                .put("type", "OBJECT")
                .put("donorName", donorName)
                .put("description", description)
                .put("objectName", objectName)
                .put("category", category)
                .put("estimatedValue", estimatedValue)
                .put("quantity", quantity)
                .toString();
    }

    private Long createMonetaryDonation(Long campaignId, String donorName, String description, Double amount, String currency) throws Exception {
        MvcResult result = mockMvc.perform(post("/donation")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(monetaryJson(campaignId, donorName, description, amount, currency)))
                .andExpect(status().isCreated())
                .andReturn();
        JsonNode json = objectMapper.readTree(result.getResponse().getContentAsString());
        return json.get("id").asLong();
    }

    @Test
    void listDonations_WhenEmpty_ShouldReturn204() throws Exception {
        mockMvc.perform(get("/donation"))
                .andExpect(status().isNoContent());
    }

    @Test
    void listDonations_WhenHasDonations_ShouldReturn200() throws Exception {
        when(campaignFacade.getCampaignById(1L)).thenReturn(Optional.of(activeCampaign));

        createMonetaryDonation(1L, "Juan Perez", "Donación monetaria", 50000.0, "CLP");

        mockMvc.perform(get("/donation"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].donorName").value("Juan Perez"));
    }

    @Test
    void createMonetaryDonation_ShouldReturn201() throws Exception {
        when(campaignFacade.getCampaignById(1L)).thenReturn(Optional.of(activeCampaign));

        mockMvc.perform(post("/donation")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(monetaryJson(1L, "María García", "Donación para la causa", 100000.0, "CLP")))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.donorName").value("María García"))
                .andExpect(jsonPath("$.description").value("Donación para la causa"))
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.registrationDate").isNotEmpty());
    }

    @Test
    void createObjectDonation_ShouldReturn201() throws Exception {
        when(campaignFacade.getCampaignById(1L)).thenReturn(Optional.of(activeCampaign));

        mockMvc.perform(post("/donation")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectJson(1L, "Carlos López", "Donación de equipo", "Laptop", "Electrónica", 800000.0, 2)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.donorName").value("Carlos López"))
                .andExpect(jsonPath("$.id").isNumber());
    }

    @Test
    void createDonation_WhenCampaignNotFound_ShouldReturn400() throws Exception {
        when(campaignFacade.getCampaignById(99L)).thenReturn(Optional.empty());

        mockMvc.perform(post("/donation")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(monetaryJson(99L, "Test", "Test", 100.0, "USD")))
                .andExpect(status().isBadRequest());
    }

    @Test
    void createDonation_WhenCampaignInactive_ShouldReturn400() throws Exception {
        CampaignModel inactiveCampaign = new CampaignModel();
        inactiveCampaign.setId(2L);
        inactiveCampaign.setNombre("Inactiva");
        inactiveCampaign.setDescripcion("Desc");
        inactiveCampaign.setEstado(CampaignStatus.PLANNED);
        when(campaignFacade.getCampaignById(2L)).thenReturn(Optional.of(inactiveCampaign));

        mockMvc.perform(post("/donation")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(monetaryJson(2L, "Test", "Test", 100.0, "USD")))
                .andExpect(status().isBadRequest());
    }

    @Test
    void createDonation_WithMissingMonetaryFields_ShouldReturn400() throws Exception {
        when(campaignFacade.getCampaignById(1L)).thenReturn(Optional.of(activeCampaign));

        String json = objectMapper.createObjectNode()
                .put("campaignId", 1)
                .put("type", "MONETARY")
                .put("donorName", "Test")
                .put("description", "Test")
                .toString();

        mockMvc.perform(post("/donation")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isBadRequest());
    }

    @Test
    void createDonation_WithMissingObjectFields_ShouldReturn400() throws Exception {
        when(campaignFacade.getCampaignById(1L)).thenReturn(Optional.of(activeCampaign));

        String json = objectMapper.createObjectNode()
                .put("campaignId", 1)
                .put("type", "OBJECT")
                .put("donorName", "Test")
                .put("description", "Test")
                .toString();

        mockMvc.perform(post("/donation")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isBadRequest());
    }

    @Test
    void getDonationById_WhenExists_ShouldReturn200() throws Exception {
        when(campaignFacade.getCampaignById(1L)).thenReturn(Optional.of(activeCampaign));

        Long id = createMonetaryDonation(1L, "Test Donor", "Test Desc", 50000.0, "CLP");

        mockMvc.perform(get("/donation/{id}", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.donorName").value("Test Donor"));
    }

    @Test
    void getDonationById_WhenNotExists_ShouldReturn404() throws Exception {
        mockMvc.perform(get("/donation/{id}", 999))
                .andExpect(status().isNotFound());
    }

    @Test
    void updateDonation_WhenExists_ShouldReturn200() throws Exception {
        when(campaignFacade.getCampaignById(1L)).thenReturn(Optional.of(activeCampaign));

        Long id = createMonetaryDonation(1L, "Original", "Original", 10000.0, "CLP");

        DonationUpdateRequest updateRequest = new DonationUpdateRequest();
        updateRequest.setDonorName("Actualizado");
        updateRequest.setAmount(25000.0);

        mockMvc.perform(put("/donation/{id}", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.donorName").value("Actualizado"));
    }

    @Test
    void updateDonation_WhenNotExists_ShouldReturn404() throws Exception {
        DonationUpdateRequest updateRequest = new DonationUpdateRequest();
        updateRequest.setDonorName("No Existe");

        mockMvc.perform(put("/donation/{id}", 999)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateRequest)))
                .andExpect(status().isNotFound());
    }

    @Test
    void deleteDonation_WhenExists_ShouldReturn204() throws Exception {
        when(campaignFacade.getCampaignById(1L)).thenReturn(Optional.of(activeCampaign));

        Long id = createMonetaryDonation(1L, "Para Borrar", "Desc", 1000.0, "CLP");

        mockMvc.perform(delete("/donation/{id}", id))
                .andExpect(status().isNoContent());
    }

    @Test
    void deleteDonation_WhenNotExists_ShouldReturn404() throws Exception {
        mockMvc.perform(delete("/donation/{id}", 999))
                .andExpect(status().isNotFound());
    }

    @Test
    void getDonationCount_ShouldReturn200() throws Exception {
        when(campaignFacade.getCampaignById(1L)).thenReturn(Optional.of(activeCampaign));

        createMonetaryDonation(1L, "Test", "Desc", 100.0, "USD");

        mockMvc.perform(get("/donation/count"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").value(1));
    }

    @Test
    void getDonorCount_ShouldReturn200() throws Exception {
        when(campaignFacade.getCampaignById(1L)).thenReturn(Optional.of(activeCampaign));

        createMonetaryDonation(1L, "Juan", "Desc", 100.0, "USD");
        createMonetaryDonation(1L, "María", "Desc", 200.0, "USD");

        mockMvc.perform(get("/donation/donors/count"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").value(2));
    }

    @Test
    void fullCrudLifecycle_MonetaryDonation_ShouldWork() throws Exception {
        when(campaignFacade.getCampaignById(1L)).thenReturn(Optional.of(activeCampaign));

        Long id = createMonetaryDonation(1L, "Lifecycle Donor", "Full lifecycle test", 50000.0, "CLP");

        mockMvc.perform(get("/donation/{id}", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.donorName").value("Lifecycle Donor"));

        DonationUpdateRequest updateRequest = new DonationUpdateRequest();
        updateRequest.setDonorName("Updated Donor");
        updateRequest.setAmount(75000.0);
        updateRequest.setCurrency("USD");

        mockMvc.perform(put("/donation/{id}", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.donorName").value("Updated Donor"));

        mockMvc.perform(delete("/donation/{id}", id))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/donation/{id}", id))
                .andExpect(status().isNotFound());
    }

    @Test
    void fullCrudLifecycle_ObjectDonation_ShouldWork() throws Exception {
        when(campaignFacade.getCampaignById(1L)).thenReturn(Optional.of(activeCampaign));

        MvcResult result = mockMvc.perform(post("/donation")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectJson(1L, "Object Donor", "Laptop donation", "MacBook Pro", "Electrónica", 1200000.0, 1)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.donorName").value("Object Donor"))
                .andReturn();

        Long id = objectMapper.readTree(result.getResponse().getContentAsString()).get("id").asLong();

        mockMvc.perform(get("/donation/{id}", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.donorName").value("Object Donor"));

        DonationUpdateRequest updateRequest = new DonationUpdateRequest();
        updateRequest.setDonorName("Updated Object Donor");
        updateRequest.setQuantity(3);

        mockMvc.perform(put("/donation/{id}", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.donorName").value("Updated Object Donor"));

        mockMvc.perform(delete("/donation/{id}", id))
                .andExpect(status().isNoContent());
    }
}
