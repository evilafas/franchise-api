package co.com.franchise.api.handler;

import org.springframework.web.reactive.function.server.ServerRequest;
import org.springframework.web.server.ServerWebInputException;
import reactor.core.publisher.Mono;

/**
 * Lee el cuerpo de la petición y falla con 400 si viene vacío.
 */
final class RequestBodies {

    static final String BODY_REQUIRED = "El cuerpo de la petición es obligatorio";

    private RequestBodies() {
    }

    static <T> Mono<T> required(ServerRequest request, Class<T> type) {
        return request.bodyToMono(type)
                .switchIfEmpty(Mono.error(() -> new ServerWebInputException(BODY_REQUIRED)));
    }
}
