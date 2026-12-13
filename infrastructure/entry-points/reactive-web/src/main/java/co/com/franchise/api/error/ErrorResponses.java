package co.com.franchise.api.error;

import co.com.franchise.model.exception.BusinessException;
import lombok.extern.java.Log;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ProblemDetail;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.server.HandlerFilterFunction;
import org.springframework.web.reactive.function.server.ServerRequest;
import org.springframework.web.reactive.function.server.ServerResponse;
import org.springframework.web.server.ServerWebInputException;
import reactor.core.publisher.Mono;

import java.net.URI;
import java.util.logging.Level;

/**
 * Traduce cualquier error de los handlers a una respuesta Problem Details (RFC 9457)
 * con un campo adicional {@code code} estable para los clientes.
 *
 * <ul>
 *   <li>Errores de negocio: VALIDATION → 400, NOT_FOUND → 404, CONFLICT → 409.</li>
 *   <li>Cuerpo ausente o JSON inválido → 400 INVALID_REQUEST.</li>
 *   <li>Cualquier otro error → 500 INTERNAL_ERROR, sin exponer detalles internos.</li>
 * </ul>
 */
@Log
@Component
public class ErrorResponses {

    static final String INVALID_REQUEST = "INVALID_REQUEST";
    static final String INTERNAL_ERROR = "INTERNAL_ERROR";

    /** Filtro que se aplica a todas las rutas de la API. */
    public HandlerFilterFunction<ServerResponse, ServerResponse> filter() {
        return (request, next) -> next.handle(request).onErrorResume(error -> toResponse(error, request));
    }

    public Mono<ServerResponse> toResponse(Throwable error, ServerRequest request) {
        if (error instanceof BusinessException businessException) {
            return problem(statusOf(businessException), businessException.getMessage(),
                    businessException.getCode(), request);
        }
        if (error instanceof ServerWebInputException inputException) {
            return problem(HttpStatus.BAD_REQUEST, inputDetail(inputException), INVALID_REQUEST, request);
        }
        log.log(Level.SEVERE, "Error no controlado en " + request.method() + " " + request.path(), error);
        return problem(HttpStatus.INTERNAL_SERVER_ERROR, "Ocurrió un error inesperado", INTERNAL_ERROR, request);
    }

    private static HttpStatus statusOf(BusinessException exception) {
        return switch (exception.getType()) {
            case VALIDATION -> HttpStatus.BAD_REQUEST;
            case NOT_FOUND -> HttpStatus.NOT_FOUND;
            case CONFLICT -> HttpStatus.CONFLICT;
        };
    }

    private static String inputDetail(ServerWebInputException exception) {
        String reason = exception.getReason();
        return reason != null && reason.startsWith("El cuerpo")
                ? reason
                : "El cuerpo de la petición no es un JSON válido o tiene tipos incorrectos";
    }

    private static Mono<ServerResponse> problem(HttpStatus status, String detail, String code,
                                                ServerRequest request) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(status, detail);
        problem.setTitle(status.getReasonPhrase());
        problem.setInstance(URI.create(request.path()));
        problem.setProperty("code", code);
        return ServerResponse.status(status)
                .contentType(MediaType.APPLICATION_PROBLEM_JSON)
                .bodyValue(problem);
    }
}
