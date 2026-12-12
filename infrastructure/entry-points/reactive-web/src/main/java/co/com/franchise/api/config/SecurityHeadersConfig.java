package co.com.franchise.api.config;

import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import org.springframework.web.server.WebFilter;
import org.springframework.web.server.WebFilterChain;
import reactor.core.publisher.Mono;

@Component
public class SecurityHeadersConfig implements WebFilter {

    static final String API_CSP = "default-src 'self'; frame-ancestors 'self'; form-action 'self'";
    /**
     * Swagger UI necesita estilos en línea e íconos embebidos (data:). Solo se relaja
     * la política en sus rutas; la API conserva la política estricta.
     */
    static final String SWAGGER_CSP = "default-src 'self'; style-src 'self' 'unsafe-inline'; "
            + "img-src 'self' data:; frame-ancestors 'self'; form-action 'self'";

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, WebFilterChain chain) {
        HttpHeaders headers = exchange.getResponse().getHeaders();
        boolean swagger = exchange.getRequest().getPath().value().startsWith("/swagger-ui");
        headers.set("Content-Security-Policy", swagger ? SWAGGER_CSP : API_CSP);
        headers.set("Strict-Transport-Security", "max-age=31536000; includeSubDomains; preload");
        headers.set("X-Content-Type-Options", "nosniff");
        headers.remove("Server");
        headers.set("Cache-Control", "no-store");
        headers.set("Pragma", "no-cache");
        headers.set("Referrer-Policy", "strict-origin-when-cross-origin");
        return chain.filter(exchange);
    }
}
