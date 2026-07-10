package cl.duoc.exception;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.net.UnknownHostException;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class ApiExceptionHandlerTest {

    @InjectMocks
    private ApiExceptionHandler handler;

    @Test
    void handleUnknownHostException_returns503() {
        UnknownHostException ex = new UnknownHostException("host not found");

        ResponseEntity<StandardAPIException> response = handler.handleUnknownHostException(ex);

        assertEquals(HttpStatus.SERVICE_UNAVAILABLE, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("Error de conexion", response.getBody().getTitle());
        assertEquals("error-1024", response.getBody().getCode());
        assertEquals("host not found", response.getBody().getDetail());
    }

    @Test
    void handleBusinessRuleException_returnsDynamicStatus() {
        BusinessRuleException ex = new BusinessRuleException("logout", "False", HttpStatus.FORBIDDEN);

        ResponseEntity<StandardAPIException> response = handler.handleBusinessRuleException(ex);

        assertEquals(HttpStatus.FORBIDDEN, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("Error de validacion", response.getBody().getTitle());
        assertEquals("logout", response.getBody().getCode());
        assertEquals("False", response.getBody().getDetail());
    }

    @Test
    void handleBusinessRuleException_withIdAndMessage() {
        BusinessRuleException ex = new BusinessRuleException(42L, "ERR-001", "Something went wrong", HttpStatus.BAD_REQUEST);

        ResponseEntity<StandardAPIException> response = handler.handleBusinessRuleException(ex);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertEquals("ERR-001", response.getBody().getCode());
        assertEquals("Something went wrong", response.getBody().getDetail());
        assertEquals(42L, ex.getId());
    }

    @Test
    void standardAPIException_defaultFields() {
        StandardAPIException ex = new StandardAPIException("title", "code", "detail");

        assertEquals("/errors/uncategorized", ex.getType());
        assertEquals("/errors/uncategorized/bank", ex.getInstance());
        assertEquals("title", ex.getTitle());
        assertEquals("code", ex.getCode());
        assertEquals("detail", ex.getDetail());
    }

    @Test
    void standardAPIException_setters() {
        StandardAPIException ex = new StandardAPIException("t", "c", "d");
        ex.setType("/custom/type");
        ex.setInstance("/custom/instance");
        ex.setTitle("new-title");
        ex.setCode("new-code");
        ex.setDetail("new-detail");

        assertEquals("/custom/type", ex.getType());
        assertEquals("/custom/instance", ex.getInstance());
        assertEquals("new-title", ex.getTitle());
        assertEquals("new-code", ex.getCode());
        assertEquals("new-detail", ex.getDetail());
    }
}