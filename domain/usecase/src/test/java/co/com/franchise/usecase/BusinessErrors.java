package co.com.franchise.usecase;

import co.com.franchise.model.exception.BusinessErrorMessage;
import co.com.franchise.model.exception.BusinessException;

import java.util.function.Predicate;

/**
 * Utilidad de pruebas: verifica que un error sea la BusinessException esperada.
 */
public final class BusinessErrors {

    private BusinessErrors() {
    }

    public static Predicate<Throwable> is(BusinessErrorMessage expected) {
        return error -> error instanceof BusinessException businessException
                && businessException.getErrorMessage() == expected;
    }
}
