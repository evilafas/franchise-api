package co.com.franchise.model.branch;

import co.com.franchise.model.exception.BusinessErrorMessage;
import co.com.franchise.model.exception.BusinessException;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class BranchTest {

    @Test
    void createAsociaLaSucursalASuFranquicia() {
        Branch branch = Branch.create("franchise-1", " Centro ");

        assertThat(branch.getId()).isNotBlank();
        assertThat(branch.getFranchiseId()).isEqualTo("franchise-1");
        assertThat(branch.getName()).isEqualTo("Centro");
    }

    @Test
    void createRechazaFranquiciaVacia() {
        assertThatThrownBy(() -> Branch.create(" ", "Centro"))
                .isInstanceOf(BusinessException.class)
                .extracting("errorMessage").isEqualTo(BusinessErrorMessage.INVALID_ID);
    }

    @Test
    void createRechazaNombreInvalido() {
        assertThatThrownBy(() -> Branch.create("franchise-1", ""))
                .isInstanceOf(BusinessException.class)
                .extracting("errorMessage").isEqualTo(BusinessErrorMessage.INVALID_NAME);
    }

    @Test
    void renameConservaIdYFranquicia() {
        Branch original = Branch.create("franchise-1", "Centro");

        Branch renamed = original.rename("Norte");

        assertThat(renamed.getName()).isEqualTo("Norte");
        assertThat(renamed.getId()).isEqualTo(original.getId());
        assertThat(renamed.getFranchiseId()).isEqualTo("franchise-1");
        assertThat(original.getName()).isEqualTo("Centro");
    }
}
