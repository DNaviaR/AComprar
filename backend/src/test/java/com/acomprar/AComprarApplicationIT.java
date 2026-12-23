package com.acomprar;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class AComprarApplicationIT extends AbstractIntegrationTest {

    @Test
    void healthEndpointReportsUp() {
        assertThat(mvc.get().uri("/actuator/health"))
                .hasStatusOk()
                .bodyJson()
                .extractingPath("$.status")
                .isEqualTo("UP");
    }

    @Test
    void flywayLoadsInitialCategories() {
        Integer categories = jdbc.queryForObject("SELECT COUNT(*) FROM category", Integer.class);
        assertThat(categories).isEqualTo(8);
    }

    @Test
    void openApiDocsAreAvailable() {
        assertThat(mvc.get().uri("/v3/api-docs"))
                .hasStatusOk()
                .bodyJson()
                .extractingPath("$.info.title")
                .isEqualTo("AComprar API");
    }
}
