package cl.duoc.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.*;
import org.springframework.web.client.RestTemplate;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class KeycloakRestServiceTest {

    @Mock
    private RestTemplate restTemplate;

    @InjectMocks
    private KeycloakRestService service;

    private void setField(String fieldName, String value) throws Exception {
        var field = KeycloakRestService.class.getDeclaredField(fieldName);
        field.setAccessible(true);
        field.set(service, value);
    }

    @Test
    void login_sendsFormEncodedRequest() throws Exception {
        setField("keycloakTokenUri", "http://kc/token");
        setField("clientId", "my-client");
        setField("grantType", "password");
        setField("clientSecret", "secret");
        setField("scope", "profile");

        when(restTemplate.postForObject(eq("http://token"), any(HttpEntity.class), eq(String.class)))
                .thenReturn("{\"access_token\":\"abc\"}");

        // Use actual uri
        setField("keycloakTokenUri", "http://token");
        String result = service.login("user1", "pass1");

        assertEquals("{\"access_token\":\"abc\"}", result);
        verify(restTemplate).postForObject(eq("http://token"), any(HttpEntity.class), eq(String.class));
    }

    @Test
    void logout_sendsFormEncodedRequest() throws Exception {
        setField("clientId", "my-client");
        setField("clientSecret", "secret");
        setField("keycloakLogout", "http://kc/logout");

        service.logout("refresh-token-123");

        verify(restTemplate).postForObject(eq("http://kc/logout"), any(HttpEntity.class), eq(String.class));
    }

    @Test
    void refresh_sendsFormEncodedRequest() throws Exception {
        setField("keycloakTokenUri", "http://kc/token");
        setField("clientId", "my-client");
        setField("clientSecret", "secret");
        setField("grantTypeRefresh", "refresh_token");

        when(restTemplate.postForObject(eq("http://kc/token"), any(HttpEntity.class), eq(String.class)))
                .thenReturn("{\"access_token\":\"new-at\"}");

        String result = service.refresh("refresh-token-xyz");

        assertEquals("{\"access_token\":\"new-at\"}", result);
    }

    @Test
    void getRoles_parsesRolesFromUserInfo() throws Exception {
        setField("keycloakUserInfo", "http://kc/userinfo");

        String userInfoJson = "{\"roles\":[\"admin\",\"user\"]}";
        HttpHeaders headers = new HttpHeaders();
        headers.set("Authorization", "Bearer mytoken");
        HttpEntity<String> entity = new HttpEntity<>(headers);

        when(restTemplate.exchange(eq("http://kc/userinfo"), eq(HttpMethod.GET), any(HttpEntity.class), eq(String.class)))
                .thenReturn(new ResponseEntity<>(userInfoJson, HttpStatus.OK));

        var roles = service.getRoles("mytoken");

        assertEquals(2, roles.size());
        assertTrue(roles.contains("admin"));
        assertTrue(roles.contains("user"));
    }

    @Test
    void getUserInfo_sendsAuthorizationHeader() throws Exception {
        setField("keycloakUserInfo", "http://kc/userinfo");

        when(restTemplate.exchange(eq("http://kc/userinfo"), eq(HttpMethod.GET), any(HttpEntity.class), eq(String.class)))
                .thenReturn(new ResponseEntity<>("{\"sub\":\"123\"}", HttpStatus.OK));

        String result = service.getUserInfo("my-jwt-token");

        assertEquals("{\"sub\":\"123\"}", result);
    }

    @Test
    void checkValidity_delegatesToGetUserInfo() throws Exception {
        setField("keycloakUserInfo", "http://kc/userinfo");

        when(restTemplate.exchange(eq("http://kc/userinfo"), eq(HttpMethod.GET), any(HttpEntity.class), eq(String.class)))
                .thenReturn(new ResponseEntity<>("{\"active\":true}", HttpStatus.OK));

        String result = service.checkValidity("Bearer valid-token");

        assertEquals("{\"active\":true}", result);
    }
}