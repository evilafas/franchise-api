package co.com.franchise.model.exception;

/**
 * Categoría del error de negocio. El dominio no conoce HTTP: cada entry point
 * decide cómo traducir estas categorías (por ejemplo, NOT_FOUND → 404).
 */
public enum ErrorType {
    VALIDATION,
    NOT_FOUND,
    CONFLICT
}
