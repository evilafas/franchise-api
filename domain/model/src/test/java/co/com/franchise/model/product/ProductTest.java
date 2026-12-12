package co.com.franchise.model.product;

import co.com.franchise.model.branch.Branch;
import co.com.franchise.model.exception.BusinessErrorMessage;
import co.com.franchise.model.exception.BusinessException;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ProductTest {

    private final Branch branch = Branch.create("franchise-1", "Centro");

    @Test
    void createTomaLosIdsDeLaSucursal() {
        Product product = Product.create(branch, " Hamburguesa ", 10);

        assertThat(product.getId()).isNotBlank();
        assertThat(product.getFranchiseId()).isEqualTo("franchise-1");
        assertThat(product.getBranchId()).isEqualTo(branch.getId());
        assertThat(product.getName()).isEqualTo("Hamburguesa");
        assertThat(product.getStock()).isEqualTo(10);
    }

    @Test
    void createRechazaStockInvalido() {
        assertThatThrownBy(() -> Product.create(branch, "Hamburguesa", -5))
                .isInstanceOf(BusinessException.class)
                .extracting("errorMessage").isEqualTo(BusinessErrorMessage.INVALID_STOCK);
    }

    @Test
    void createRechazaNombreInvalido() {
        assertThatThrownBy(() -> Product.create(branch, null, 5))
                .isInstanceOf(BusinessException.class)
                .extracting("errorMessage").isEqualTo(BusinessErrorMessage.INVALID_NAME);
    }

    @Test
    void withStockCambiaSoloElStock() {
        Product original = Product.create(branch, "Hamburguesa", 10);

        Product updated = original.withStock(25);

        assertThat(updated.getStock()).isEqualTo(25);
        assertThat(updated.getId()).isEqualTo(original.getId());
        assertThat(updated.getName()).isEqualTo("Hamburguesa");
        assertThat(original.getStock()).isEqualTo(10);
    }

    @Test
    void withStockRechazaValorInvalido() {
        Product product = Product.create(branch, "Hamburguesa", 10);
        assertThatThrownBy(() -> product.withStock(null))
                .isInstanceOf(BusinessException.class)
                .extracting("errorMessage").isEqualTo(BusinessErrorMessage.INVALID_STOCK);
    }

    @Test
    void renameCambiaSoloElNombre() {
        Product original = Product.create(branch, "Hamburguesa", 10);

        Product renamed = original.rename("Perro caliente");

        assertThat(renamed.getName()).isEqualTo("Perro caliente");
        assertThat(renamed.getStock()).isEqualTo(10);
        assertThat(original.getName()).isEqualTo("Hamburguesa");
    }

    @Test
    void topStockProductExponeSucursalYProducto() {
        TopStockProduct top = TopStockProduct.builder()
                .branchId("b1").branchName("Centro")
                .productId("p1").productName("Hamburguesa").stock(40)
                .build();

        assertThat(top.getBranchName()).isEqualTo("Centro");
        assertThat(top.getProductName()).isEqualTo("Hamburguesa");
        assertThat(top.getStock()).isEqualTo(40);
    }
}
