package co.com.franchise.model.common;

import co.com.franchise.model.exception.BusinessErrorMessage;
import co.com.franchise.model.exception.BusinessException;
import co.com.franchise.model.exception.ErrorType;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class DomainValidationsTest {

    @Test
    void validNameQuitaEspaciosAlInicioYAlFinal() {
        assertThat(DomainValidations.validName("  Sucursal Centro  ")).isEqualTo("Sucursal Centro");
    }

    @Test
    void validNameAceptaExactamenteElMaximoDeCaracteres() {
        String name = "a".repeat(DomainValidations.MAX_NAME_LENGTH);
        assertThat(DomainValidations.validName(name)).isEqualTo(name);
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"   ", "\t"})
    void validNameRechazaNombresVacios(String name) {
        assertThatThrownBy(() -> DomainValidations.validName(name))
                .isInstanceOf(BusinessException.class)
                .extracting("errorMessage").isEqualTo(BusinessErrorMessage.INVALID_NAME);
    }

    @Test
    void validNameRechazaNombresDemasiadoLargos() {
        String name = "a".repeat(DomainValidations.MAX_NAME_LENGTH + 1);
        assertThatThrownBy(() -> DomainValidations.validName(name))
                .isInstanceOf(BusinessException.class)
                .extracting("errorMessage").isEqualTo(BusinessErrorMessage.INVALID_NAME);
    }

    @ParameterizedTest
    @ValueSource(ints = {0, 1, 500, 1_000_000})
    void validStockAceptaValoresEnRango(int stock) {
        assertThat(DomainValidations.validStock(stock)).isEqualTo(stock);
    }

    @ParameterizedTest
    @ValueSource(ints = {-1, 1_000_001})
    void validStockRechazaValoresFueraDeRango(int stock) {
        assertThatThrownBy(() -> DomainValidations.validStock(stock))
                .isInstanceOf(BusinessException.class)
                .extracting("errorMessage").isEqualTo(BusinessErrorMessage.INVALID_STOCK);
    }

    @Test
    void validStockRechazaNulo() {
        assertThatThrownBy(() -> DomainValidations.validStock(null))
                .isInstanceOf(BusinessException.class)
                .extracting("errorMessage").isEqualTo(BusinessErrorMessage.INVALID_STOCK);
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"  "})
    void validIdRechazaIdsVacios(String id) {
        assertThatThrownBy(() -> DomainValidations.validId(id))
                .isInstanceOf(BusinessException.class)
                .extracting("errorMessage").isEqualTo(BusinessErrorMessage.INVALID_ID);
    }

    @Test
    void validIdAceptaIdsConContenido() {
        assertThat(DomainValidations.validId("abc")).isEqualTo("abc");
    }

    @Test
    void businessExceptionExponeCodigoTipoYMensaje() {
        BusinessException exception = new BusinessException(BusinessErrorMessage.FRANCHISE_NOT_FOUND);

        assertThat(exception.getCode()).isEqualTo("FRANCHISE_NOT_FOUND");
        assertThat(exception.getType()).isEqualTo(ErrorType.NOT_FOUND);
        assertThat(exception.getMessage()).isEqualTo("La franquicia no existe");
    }
}
