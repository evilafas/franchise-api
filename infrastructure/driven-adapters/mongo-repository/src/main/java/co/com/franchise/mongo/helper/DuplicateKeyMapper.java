package co.com.franchise.mongo.helper;

import co.com.franchise.model.exception.BusinessErrorMessage;
import co.com.franchise.model.exception.BusinessException;
import org.springframework.dao.DuplicateKeyException;
import reactor.core.publisher.Mono;

import java.util.function.Function;

/**
 * Traduce la violación de un índice único de MongoDB al error de negocio correspondiente.
 */
public final class DuplicateKeyMapper {

    private DuplicateKeyMapper() {
    }

    public static <T> Function<Mono<T>, Mono<T>> mapDuplicateTo(BusinessErrorMessage errorMessage) {
        return mono -> mono.onErrorMap(DuplicateKeyException.class, error -> new BusinessException(errorMessage));
    }
}
