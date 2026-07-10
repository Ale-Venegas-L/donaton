package cl.duoc.infra.gateway;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.reactive.AutoConfigureWebTestClient;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.reactive.server.WebTestClient;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureWebTestClient
@ActiveProfiles("test")
class GatewayRouteTest {

    @Autowired
    private WebTestClient webTestClient;

    @Test
    void authRoute_matchesApiAuth_bypassesAuthFilter() {
        webTestClient.get().uri("/api/auth/login")
                .exchange()
                .expectStatus().is5xxServerError();
    }

    @Test
    void campaignRoute_matchesApiCampaigns() {
        webTestClient.get().uri("/api/campaigns")
                .exchange()
                .expectStatus().isUnauthorized();
    }

    @Test
    void donationRoute_matchesApiDonation() {
        webTestClient.get().uri("/api/donation")
                .exchange()
                .expectStatus().isUnauthorized();
    }

    @Test
    void volunteersRoute_matchesApiVolunteers() {
        webTestClient.get().uri("/api/volunteers")
                .exchange()
                .expectStatus().isUnauthorized();
    }

    @Test
    void unknownRoute_returnsNotFound() {
        webTestClient.get().uri("/api/unknown")
                .exchange()
                .expectStatus().isNotFound();
    }

    @Test
    void nonAuthRoute_withBearerHeader_returns500Or401() {
        webTestClient.get().uri("/api/campaigns")
                .header("Authorization", "Bearer test-token")
                .exchange()
                .expectStatus().value(status ->
                        org.junit.jupiter.api.Assertions.assertTrue(
                                status == 401 || status == 500 || status == 502,
                                "Expected 401, 500, or 502 but got " + status));
    }
}