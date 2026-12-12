package co.com.franchise.model.exception;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

/**
 * Catálogo de errores de negocio: código estable para los clientes de la API,
 * categoría y mensaje legible.
 */
@Getter
@RequiredArgsConstructor
public enum BusinessErrorMessage {

    INVALID_ID(ErrorType.VALIDATION, "El identificador es obligatorio"),
    INVALID_NAME(ErrorType.VALIDATION, "El nombre es obligatorio y debe tener máximo 60 caracteres"),
    INVALID_STOCK(ErrorType.VALIDATION, "El stock es obligatorio y debe estar entre 0 y 1000000"),

    FRANCHISE_NOT_FOUND(ErrorType.NOT_FOUND, "La franquicia no existe"),
    BRANCH_NOT_FOUND(ErrorType.NOT_FOUND, "La sucursal no existe en la franquicia indicada"),
    PRODUCT_NOT_FOUND(ErrorType.NOT_FOUND, "El producto no existe en la sucursal indicada"),

    FRANCHISE_NAME_DUPLICATED(ErrorType.CONFLICT, "Ya existe una franquicia con ese nombre"),
    BRANCH_NAME_DUPLICATED(ErrorType.CONFLICT, "Ya existe una sucursal con ese nombre en la franquicia"),
    PRODUCT_NAME_DUPLICATED(ErrorType.CONFLICT, "Ya existe un producto con ese nombre en la sucursal");

    private final ErrorType type;
    private final String message;
}
