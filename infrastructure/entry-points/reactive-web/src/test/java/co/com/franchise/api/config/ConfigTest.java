package co.com.franchise.api.config;

import org.junit.jupiter.api.Test;
import org.springframework.test.web.reactive.server.WebTestClient;
import org.springframework.web.reactive.function.server.ServerResponse;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.web.reactive.function.server.RequestPredicates.GET;
import static org.springframework.web.reactive.function.server.RouterFunctions.route;

class ConfigTest {

    private final WebTestClient webTestClient = WebTestClient
            .bindToRouterFunction(route(GET("/ping"), request -> ServerResponse.ok().build()))
            .webFilter(new SecurityHeadersConfig())
            .build();

    @Test
    void agregaLasCabecerasDeSeguridad() {
        webTestClient.get()
                .uri("/ping")
                .exchange()
                .expectStatus().isOk()
                .expectHeader().valueEquals("Content-Security-Policy",
                        "default-src 'self'; frame-ancestors 'self'; form-action 'self'")
                .expectHeader().valueEquals("Strict-Transport-Security", "max-age=31536000; includeSubDomains; preload")
                .expectHeader().valueEquals("X-Content-Type-Options", "nosniff")
                .expectHeader().doesNotExist("Server")
                .expectHeader().valueEquals("Cache-Control", "no-store")
                .expectHeader().valueEquals("Pragma", "no-cache")
                .expectHeader().valueEquals("Referrer-Policy", "strict-origin-when-cross-origin");
    }

    @Test
    void relajaLaPoliticaDeContenidoSoloEnSwaggerUi() {
        WebTestClient swaggerClient = WebTestClient
                .bindToRouterFunction(route(GET("/swagger-ui/index.html"), request -> ServerResponse.ok().build()))
                .webFilter(new SecurityHeadersConfig())
                .build();

        swaggerClient.get().uri("/swagger-ui/index.html").exchange()
                .expectHeader().valueEquals("Content-Security-Policy", SecurityHeadersConfig.SWAGGER_CSP);
    }

    @Test
    void openApiTieneTituloYVersion() {
        var openApi = new OpenApiConfig().franchiseOpenApi();

        assertThat(openApi.getInfo().getTitle()).isEqualTo("Franchise API");
        assertThat(openApi.getInfo().getVersion()).isEqualTo("1.0.0");
    }
}
