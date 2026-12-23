package com.acomprar.auth;

import static org.assertj.core.api.Assertions.assertThat;

import com.acomprar.AbstractIntegrationTest;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.assertj.MvcTestResult;

class AuthApiIT extends AbstractIntegrationTest {

    private MvcTestResult send(String uri, String json) {
        return mvc.post()
                .uri(uri)
                .contentType(MediaType.APPLICATION_JSON)
                .content(json)
                .exchange();
    }

    @Test
    void registersAUserAndReturnsAToken() {
        assertThat(send("/api/v1/auth/register", """
                        {"email": "Ana@Example.com", "password": "12345678"}
                        """))
                .hasStatus(HttpStatus.CREATED)
                .bodyJson()
                .hasPathSatisfying("$.token", v -> v.assertThat().asString().isNotBlank())
                .extractingPath("$.email")
                .isEqualTo("ana@example.com");
    }

    @Test
    void storesTheHashAndNotThePassword() {
        String hash = jdbc.queryForObject(
                "SELECT password_hash FROM app_user WHERE email = 'diego@example.com'", String.class);
        assertThat(hash).startsWith("{bcrypt}").doesNotContain(PASSWORD);
    }

    @Test
    void rejectsADuplicatedEmail() {
        assertThat(send("/api/v1/auth/register", """
                        {"email": "DIEGO@example.com", "password": "12345678"}
                        """)).hasStatus(HttpStatus.CONFLICT);
    }

    @Test
    void validatesEmailAndPassword() {
        assertThat(send("/api/v1/auth/register", """
                        {"email": "no-es-un-email", "password": "corta"}
                        """))
                .hasStatus(HttpStatus.BAD_REQUEST)
                .bodyJson()
                .hasPathSatisfying("$.errors.email", v -> v.assertThat().isEqualTo("Email no válido"))
                .extractingPath("$.errors.password")
                .isEqualTo("La contraseña debe tener entre 8 y 72 caracteres");
    }

    @Test
    void logsInWithTheRightPassword() {
        assertThat(send("/api/v1/auth/login", """
                        {"email": "diego@example.com", "password": "%s"}
                        """.formatted(PASSWORD)))
                .hasStatusOk()
                .bodyJson()
                .extractingPath("$.token")
                .asString()
                .isNotBlank();
    }

    @Test
    void rejectsAWrongPasswordWithoutSayingWhy() {
        assertThat(send("/api/v1/auth/login", """
                        {"email": "diego@example.com", "password": "otra-cosa"}
                        """))
                .hasStatus(HttpStatus.UNAUTHORIZED)
                .bodyJson()
                .extractingPath("$.detail")
                .isEqualTo("Email o contraseña incorrectos");

        assertThat(send("/api/v1/auth/login", """
                        {"email": "nadie@example.com", "password": "otra-cosa"}
                        """))
                .hasStatus(HttpStatus.UNAUTHORIZED)
                .bodyJson()
                .extractingPath("$.detail")
                .isEqualTo("Email o contraseña incorrectos");
    }

    @Test
    void returnsTheCurrentUser() {
        assertThat(get("/api/v1/auth/me"))
                .hasStatusOk()
                .bodyJson()
                .extractingPath("$.email")
                .isEqualTo("diego@example.com");
    }

    @Test
    void rejectsAnInvalidToken() {
        assertThat(mvc.get().uri("/api/v1/auth/me").header(HttpHeaders.AUTHORIZATION, "Bearer no-es-un-token"))
                .hasStatus(HttpStatus.UNAUTHORIZED);
    }
}
