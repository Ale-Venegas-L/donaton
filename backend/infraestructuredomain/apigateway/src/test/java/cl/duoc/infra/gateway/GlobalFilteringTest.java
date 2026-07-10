package cl.duoc.infra.gateway;

import cl.duoc.infra.gateway.setups.GlobalPreFiltering;
import org.junit.jupiter.api.Test;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.mock.http.server.reactive.MockServerHttpRequest;
import org.springframework.mock.web.server.MockServerWebExchange;
import org.springframework.web.server.ServerWebExchange;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class GlobalFilteringTest {

    @Test
    void preFilter_callsChainFilter() {
        GlobalPreFiltering preFilter = new GlobalPreFiltering();
        GatewayFilterChain chain = mock(GatewayFilterChain.class);
        when(chain.filter(any())).thenReturn(reactor.core.publisher.Mono.empty());

        MockServerHttpRequest request = MockServerHttpRequest.get("http://localhost/test").build();
        ServerWebExchange exchange = MockServerWebExchange.from(request);

        preFilter.filter(exchange, chain).block();

        verify(chain).filter(exchange);
    }

    @Test
    void postFilter_callsChainThenExecutesRunnable() {
        var postFilterConfig = new cl.duoc.infra.gateway.setups.GlobalPostFiltering();
        var postFilter = postFilterConfig.postGlobalFilter();

        GatewayFilterChain chain = mock(GatewayFilterChain.class);
        when(chain.filter(any())).thenReturn(reactor.core.publisher.Mono.empty());

        MockServerHttpRequest request = MockServerHttpRequest.get("http://localhost/test").build();
        ServerWebExchange exchange = MockServerWebExchange.from(request);

        postFilter.filter(exchange, chain).block();

        verify(chain).filter(exchange);
    }

    @Test
    void postFilter_returnsNonNullFilter() {
        var postFilterConfig = new cl.duoc.infra.gateway.setups.GlobalPostFiltering();
        var postFilter = postFilterConfig.postGlobalFilter();

        assertNotNull(postFilter);
    }
}