package cl.duoc.controller;

import cl.duoc.exception.BusinessRuleException;
import cl.duoc.service.JwtService;
import cl.duoc.service.KeycloakRestService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Map;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(IndexController.class)
class IndexControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private KeycloakRestService restService;

    @MockBean
    private JwtService jwtService;

    private final ObjectMapper mapper = new ObjectMapper();

    @Test
    void login_delegatesToRestService() throws Exception {
        String tokenResponse = "{\"access_token\":\"at\",\"refresh_token\":\"rt\"}";
        when(restService.login("user1", "pass1")).thenReturn(tokenResponse);

        mockMvc.perform(post("/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(mapper.writeValueAsString(Map.of("username", "user1", "password", "pass1"))))
                .andExpect(status().isOk())
                .andExpect(content().string(tokenResponse));

        verify(restService).login("user1", "pass1");
    }

    @Test
    void logout_success() throws Exception {
        doNothing().when(restService).logout("refresh-token");

        mockMvc.perform(post("/auth/logout")
                        .param("refresh_token", "refresh-token"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.logout").value("true"));
    }

    @Test
    void logout_failure_throwsBusinessRuleException() throws Exception {
        doThrow(new RuntimeException("invalid token")).when(restService).logout("bad-token");

        mockMvc.perform(post("/auth/logout")
                        .param("refresh_token", "bad-token"))
                .andExpect(status().isForbidden());
    }

    @Test
    void refresh_success() throws Exception {
        String refreshResponse = "{\"access_token\":\"new-at\"}";
        when(restService.refresh("refresh-token")).thenReturn(refreshResponse);

        mockMvc.perform(post("/auth/refresh")
                        .param("refresh_token", "refresh-token"))
                .andExpect(status().isOk())
                .andExpect(content().string(refreshResponse));
    }

    @Test
    void refresh_failure_throwsBusinessRuleException() throws Exception {
        when(restService.refresh("bad-token")).thenThrow(new RuntimeException("expired"));

        mockMvc.perform(post("/auth/refresh")
                        .param("refresh_token", "bad-token"))
                .andExpect(status().isForbidden());
    }

    @Test
    void register_success() throws Exception {
        doNothing().when(restService).registerUser("newuser", "pass123", "a@b.com", "John", "Doe");

        mockMvc.perform(post("/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(mapper.writeValueAsString(Map.of(
                                "username", "newuser",
                                "password", "pass123",
                                "email", "a@b.com",
                                "firstName", "John",
                                "lastName", "Doe"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("User registered successfully"));
    }

    @Test
    void register_missingUsernameAndPassword_returnsBadRequest() throws Exception {
        mockMvc.perform(post("/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(mapper.writeValueAsString(Map.of("email", "a@b.com"))))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Username and password are required"));
    }

    @Test
    void register_missingOnlyUsername_returnsBadRequest() throws Exception {
        mockMvc.perform(post("/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(mapper.writeValueAsString(Map.of("password", "pass123"))))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Username and password are required"));
    }

    @Test
    void register_exception_returnsConflict() throws Exception {
        doThrow(new RuntimeException("user exists")).when(restService)
                .registerUser("dup", "pass", null, null, null);

        mockMvc.perform(post("/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(mapper.writeValueAsString(Map.of("username", "dup", "password", "pass"))))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.error").value("Registration failed: user exists"));
    }

    @Test
    void valid_tokenIsValid() throws Exception {
        doNothing().when(restService).checkValidity("Bearer valid-token");

        mockMvc.perform(get("/auth/valid")
                        .header("Authorization", "Bearer valid-token"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.is_valid").value("true"));
    }

    @Test
    void valid_tokenIsInvalid_returnsForbidden() throws Exception {
        when(restService.checkValidity("Bearer bad-token"))
                .thenThrow(new RuntimeException("invalid"));

        mockMvc.perform(get("/auth/valid")
                        .header("Authorization", "Bearer bad-token"))
                .andExpect(status().isForbidden());
    }
}