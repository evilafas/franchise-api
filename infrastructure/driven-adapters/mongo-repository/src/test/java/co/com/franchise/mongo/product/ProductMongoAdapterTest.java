package co.com.franchise.mongo.product;

import co.com.franchise.model.branch.Branch;
import co.com.franchise.model.exception.BusinessErrorMessage;
import co.com.franchise.model.exception.BusinessException;
import co.com.franchise.model.product.Product;
import co.com.franchise.model.product.TopStockProduct;
import co.com.franchise.mongo.MongoIntegrationTest;
import co.com.franchise.mongo.branch.BranchDataRepository;
import co.com.franchise.mongo.branch.BranchMongoAdapter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import reactor.core.publisher.Flux;
import reactor.test.StepVerifier;

import java.util.function.Predicate;

import static org.assertj.core.api.Assertions.assertThat;

class ProductMongoAdapterTest extends MongoIntegrationTest {

    private ProductMongoAdapter adapter;
    private BranchMongoAdapter branchAdapter;

    private final Branch centro = Branch.create("f1", "Centro");
    private final Branch norte = Branch.create("f1", "Norte");

    @BeforeEach
    void setUp() {
        adapter = new ProductMongoAdapter(
                REPOSITORY_FACTORY.getRepository(ProductDataRepository.class), MAPPER, TEMPLATE);
        branchAdapter = new BranchMongoAdapter(
                REPOSITORY_FACTORY.getRepository(BranchDataRepository.class), MAPPER, TEMPLATE);
    }

    @Test
    void guardaYConsultaElProductoDentroDeSuSucursal() {
        Product product = Product.create(centro, "Hamburguesa", 10);

        StepVerifier.create(adapter.save(product)
                        .then(adapter.findByIdAndBranch(product.getId(), "f1", centro.getId())))
                .expectNext(product)
                .verifyComplete();
    }

    @Test
    void noEncuentraElProductoDesdeOtraSucursal() {
        Product product = Product.create(centro, "Hamburguesa", 10);

        StepVerifier.create(adapter.save(product)
                        .then(adapter.findByIdAndBranch(product.getId(), "f1", norte.getId())))
                .verifyComplete();
    }

    @Test
    void rechazaNombreDuplicadoEnLaMismaSucursal() {
        StepVerifier.create(adapter.save(Product.create(centro, "Hamburguesa", 10))
                        .then(adapter.save(Product.create(centro, "HAMBURGUESA", 3))))
                .expectErrorMatches(is(BusinessErrorMessage.PRODUCT_NAME_DUPLICATED))
                .verify();
    }

    @Test
    void permiteElMismoNombreEnSucursalesDistintas() {
        StepVerifier.create(adapter.save(Product.create(centro, "Hamburguesa", 10))
                        .then(adapter.save(Product.create(norte, "Hamburguesa", 3))))
                .expectNextMatches(product -> product.getBranchId().equals(norte.getId()))
                .verifyComplete();
    }

    @Test
    void actualizaElStock() {
        Product product = Product.create(centro, "Hamburguesa", 10);

        StepVerifier.create(adapter.save(product).then(adapter.updateStock(product.withStock(77))))
                .expectNextMatches(updated -> updated.getStock() == 77 && updated.getName().equals("Hamburguesa"))
                .verifyComplete();
    }

    @Test
    void updateStockDevuelveVacioSiElProductoNoExiste() {
        StepVerifier.create(adapter.updateStock(Product.create(centro, "Fantasma", 1))).verifyComplete();
    }

    @Test
    void actualizaElNombre() {
        Product product = Product.create(centro, "Hamburguesa", 10);

        StepVerifier.create(adapter.save(product).then(adapter.updateName(product.rename("Doble carne"))))
                .expectNextMatches(updated -> updated.getName().equals("Doble carne") && updated.getStock() == 10)
                .verifyComplete();
    }

    @Test
    void updateNameRechazaNombreDuplicado() {
        Product hamburguesa = Product.create(centro, "Hamburguesa", 10);
        Product helado = Product.create(centro, "Helado", 5);

        StepVerifier.create(adapter.save(hamburguesa).then(adapter.save(helado))
                        .then(adapter.updateName(helado.rename("hamburguesa"))))
                .expectErrorMatches(is(BusinessErrorMessage.PRODUCT_NAME_DUPLICATED))
                .verify();
    }

    @Test
    void eliminaElProductoSoloDesdeSuSucursal() {
        Product product = Product.create(centro, "Hamburguesa", 10);

        StepVerifier.create(adapter.save(product)
                        .then(adapter.delete(product.getId(), "f1", norte.getId())))
                .expectNext(false)
                .verifyComplete();
        StepVerifier.create(adapter.delete(product.getId(), "f1", centro.getId()))
                .expectNext(true)
                .verifyComplete();
        StepVerifier.create(adapter.findByIdAndBranch(product.getId(), "f1", centro.getId()))
                .verifyComplete();
    }

    @Test
    void topStockDevuelveElMayorStockDeCadaSucursalOrdenadoPorSucursal() {
        Branch sur = Branch.create("f1", "Sur");               // sucursal sin productos
        Branch ajena = Branch.create("f2", "Ajena");           // otra franquicia
        Flux<Object> seed = Flux.concat(
                branchAdapter.save(centro), branchAdapter.save(norte),
                branchAdapter.save(sur), branchAdapter.save(ajena),
                adapter.save(Product.create(norte, "Helado", 85)),
                adapter.save(Product.create(norte, "Gaseosa", 20)),
                adapter.save(Product.create(centro, "Papas", 40)),
                adapter.save(Product.create(centro, "Hamburguesa", 40)),   // empate: gana por nombre
                adapter.save(Product.create(centro, "Agua", 5)),
                adapter.save(Product.create(ajena, "Gigante", 999)));

        StepVerifier.create(seed.thenMany(adapter.findTopStockByFranchiseId("f1")).collectList())
                .assertNext(result -> {
                    assertThat(result).extracting(TopStockProduct::getBranchName)
                            .containsExactly("Centro", "Norte");
                    assertThat(result).extracting(TopStockProduct::getProductName)
                            .containsExactly("Hamburguesa", "Helado");
                    assertThat(result).extracting(TopStockProduct::getStock)
                            .containsExactly(40, 85);
                    assertThat(result.get(0).getBranchId()).isEqualTo(centro.getId());
                    assertThat(result.get(0).getProductId()).isNotBlank();
                })
                .verifyComplete();
    }

    @Test
    void topStockDevuelveVacioSiLaFranquiciaNoTieneProductos() {
        StepVerifier.create(branchAdapter.save(centro).thenMany(adapter.findTopStockByFranchiseId("f1")))
                .verifyComplete();
    }

    private static Predicate<Throwable> is(BusinessErrorMessage expected) {
        return error -> error instanceof BusinessException e && e.getErrorMessage() == expected;
    }
}
