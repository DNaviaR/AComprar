package com.acomprar.common;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/** Metadatos que aparecen en Swagger UI (/swagger-ui.html). */
@Configuration
class OpenApiConfig {

    @Bean
    OpenAPI aComprarOpenApi() {
        return new OpenAPI()
                .info(new Info()
                        .title("AComprar API")
                        .description("API para gestionar la lista de la compra mensual")
                        .version("v1"));
    }
}
