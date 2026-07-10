package cl.duoc.infra.gateway;

import cl.duoc.infra.gateway.setups.AuthFiltering;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.mock.http.server.reactive.MockServerHttpRequest;
import org.springframework.mock.web.server.MockServerWebExchange;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.server.ServerWebExchange;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class AuthFilteringTest {

    private AuthFiltering authFilter;
    private GatewayFilterChain chain;

    private static ResponseStatusException findResponseStatusException(Throwable t) {
        Throwable current = t;
        while (current != null) {
            if (current instanceof ResponseStatusException rse) {
                return rse;
            }
            current = current.getCause();
        }
        return null;
    }

    @BeforeEach
    void setUp() {
        WebClient.Builder webClientBuilder = WebClient.builder();
        authFilter = new AuthFiltering(webClientBuilder);
        chain = mock(GatewayFilterChain.class);
        when(chain.filter(any())).thenReturn(reactor.core.publisher.Mono.empty());
    }

    @Test
    void getOrder_returnsNegativeOne() {
        assertEquals(-1, authFilter.getOrder());
    }

    @Test
    void filter_bypassesAuthForApiAuthPaths() {
        MockServerHttpRequest request = MockServerHttpRequest
                .get("http://localhost/api/auth/login")
                .build();
        ServerWebExchange exchange = MockServerWebExchange.from(request);

        authFilter.filter(exchange, chain).block();

        verify(chain).filter(exchange);
    }

    @Test
    void filter_bypassesAuthForRootAuthPaths() {
        MockServerHttpRequest request = MockServerHttpRequest
                .get("http://localhost/auth/login")
                .build();
        ServerWebExchange exchange = MockServerWebExchange.from(request);

        authFilter.filter(exchange, chain).block();

        verify(chain).filter(exchange);
    }

    @Test
    void filter_bypassesAuthForApiAuthDeepPaths() {
        MockServerHttpRequest request = MockServerHttpRequest
                .get("http://localhost/api/auth/roles")
                .build();
        ServerWebExchange exchange = MockServerWebExchange.from(request);

        authFilter.filter(exchange, chain).block();

        verify(chain).filter(exchange);
    }

    @Test
    void filter_throwsUnauthorizedWhenNoAuthHeader() {
        MockServerHttpRequest request = MockServerHttpRequest
                .get("http://localhost/api/campaigns")
                .build();
        ServerWebExchange exchange = MockServerWebExchange.from(request);

        try {
            authFilter.filter(exchange, chain).block();
            fail("Expected exception");
        } catch (Exception e) {
            ResponseStatusException rse = findResponseStatusException(e);
            assertNotNull(rse, "Expected ResponseStatusException in cause chain");
            assertEquals(HttpStatus.UNAUTHORIZED, rse.getStatusCode());
        }

        verify(chain, never()).filter(any());
    }

    @Test
    void filter_throwsUnauthorizedWhenBadBearerFormat() {
        MockServerHttpRequest request = MockServerHttpRequest
                .get("http://localhost/api/campaigns")
                .header(HttpHeaders.AUTHORIZATION, "Basic abc123")
                .build();
        ServerWebExchange exchange = MockServerWebExchange.from(request);

        try {
            authFilter.filter(exchange, chain).block();
            fail("Expected exception");
        } catch (Exception e) {
            ResponseStatusException rse = findResponseStatusException(e);
            assertNotNull(rse, "Expected ResponseStatusException in cause chain");
            assertEquals(HttpStatus.UNAUTHORIZED, rse.getStatusCode());
        }
    }

    @Test
    void filter_throwsUnauthorizedWhenBearerOnlyNoToken() {
        MockServerHttpRequest request = MockServerHttpRequest
                .get("http://localhost/api/campaigns")
                .header(HttpHeaders.AUTHORIZATION, "Bearer")
                .build();
        ServerWebExchange exchange = MockServerWebExchange.from(request);

        try {
            authFilter.filter(exchange, chain).block();
            fail("Expected exception");
        } catch (Exception e) {
            ResponseStatusException rse = findResponseStatusException(e);
            assertNotNull(rse, "Expected ResponseStatusException in cause chain");
        }
    }

    @Test
    void filter_doesNotBypassForNonAuthPaths() {
        MockServerHttpRequest request = MockServerHttpRequest
                .get("http://localhost/api/campaigns")
                .header(HttpHeaders.AUTHORIZATION, "Bearer valid-token")
                .build();
        ServerWebExchange exchange = MockServerWebExchange.from(request);

        try {
            authFilter.filter(exchange, chain).block();
        } catch (Exception e) {
            // Expected: WebClient call fails because keycloak is unreachable
        }

        verify(chain, never()).filter(any());
    }
}