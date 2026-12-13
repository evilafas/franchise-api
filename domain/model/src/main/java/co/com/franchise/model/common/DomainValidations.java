package co.com.franchise.model.common;

import co.com.franchise.model.exception.BusinessErrorMessage;
import co.com.franchise.model.exception.BusinessException;

/**
 * Reglas de validación compartidas por las entidades del dominio.
 */
public final class DomainValidations {

    public static final int MAX_NAME_LENGTH = 60;
    public static final int MIN_STOCK = 0;
    public static final int MAX_STOCK = 1_000_000;

    private DomainValidations() {
    }

    /**
     * Normaliza un nombre (quita espacios al inicio y al final) y valida que no
     * quede vacío ni supere {@link #MAX_NAME_LENGTH} caracteres.
     */
    public static String validName(String name) {
        if (name == null) {
            throw new BusinessException(BusinessErrorMessage.INVALID_NAME);
        }
        String normalized = name.strip();
        if (normalized.isEmpty() || normalized.length() > MAX_NAME_LENGTH) {
            throw new BusinessException(BusinessErrorMessage.INVALID_NAME);
        }
        return normalized;
    }

    public static int validStock(Integer stock) {
        if (stock == null || stock < MIN_STOCK || stock > MAX_STOCK) {
            throw new BusinessException(BusinessErrorMessage.INVALID_STOCK);
        }
        return stock;
    }

    public static String validId(String id) {
        if (id == null || id.isBlank()) {
            throw new BusinessException(BusinessErrorMessage.INVALID_ID);
        }
        return id;
    }
}
