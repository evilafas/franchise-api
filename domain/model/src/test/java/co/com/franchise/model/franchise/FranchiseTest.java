package co.com.franchise.model.franchise;

import co.com.franchise.model.exception.BusinessException;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class FranchiseTest {

    @Test
    void createGeneraIdYNormalizaElNombre() {
        Franchise franchise = Franchise.create("  Franquicia Norte ");

        assertThat(franchise.getId()).isNotBlank();
        assertThat(franchise.getName()).isEqualTo("Franquicia Norte");
    }

    @Test
    void createGeneraIdsDistintos() {
        assertThat(Franchise.create("A").getId()).isNotEqualTo(Franchise.create("A").getId());
    }

    @Test
    void createRechazaNombreInvalido() {
        assertThatThrownBy(() -> Franchise.create(" ")).isInstanceOf(BusinessException.class);
    }

    @Test
    void renameDevuelveNuevaInstanciaSinModificarLaOriginal() {
        Franchise original = Franchise.create("Original");

        Franchise renamed = original.rename(" Nuevo ");

        assertThat(renamed.getName()).isEqualTo("Nuevo");
        assertThat(renamed.getId()).isEqualTo(original.getId());
        assertThat(original.getName()).isEqualTo("Original");
    }

    @Test
    void renameRechazaNombreInvalido() {
        Franchise franchise = Franchise.create("Original");
        assertThatThrownBy(() -> franchise.rename(null)).isInstanceOf(BusinessException.class);
    }
}
