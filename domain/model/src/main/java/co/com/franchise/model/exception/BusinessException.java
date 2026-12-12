package co.com.franchise.model.exception;

import lombok.Getter;

/**
 * Excepción de negocio. Lleva el error del catálogo para que el entry point
 * construya la respuesta sin depender del texto del mensaje.
 */
@Getter
public class BusinessException extends RuntimeException {

    private final BusinessErrorMessage errorMessage;

    public BusinessException(BusinessErrorMessage errorMessage) {
        super(errorMessage.getMessage());
        this.errorMessage = errorMessage;
    }

    public ErrorType getType() {
        return errorMessage.getType();
    }

    public String getCode() {
        return errorMessage.name();
    }
}
