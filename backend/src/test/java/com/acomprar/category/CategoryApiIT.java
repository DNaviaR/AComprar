package com.acomprar.category;

import static org.assertj.core.api.Assertions.assertThat;

import com.acomprar.AbstractIntegrationTest;
import org.junit.jupiter.api.Test;

class CategoryApiIT extends AbstractIntegrationTest {

    @Test
    void listsCategoriesInOrder() {
        assertThat(mvc.get().uri("/api/v1/categories"))
                .hasStatusOk()
                .bodyJson()
                .hasPathSatisfying("$.length()", v -> v.assertThat().isEqualTo(8))
                .extractingPath("$[0].name")
                .isEqualTo("Frutas y verduras");
    }
}
