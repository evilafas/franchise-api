package co.com.franchise.usecase.updateproductname;

import co.com.franchise.model.exception.BusinessErrorMessage;
import co.com.franchise.model.product.Product;
import co.com.franchise.model.product.gateways.ProductRepository;
import co.com.franchise.usecase.BusinessErrors;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UpdateProductNameUseCaseTest {

    private final Product existing = Product.builder()
            .id("p1").franchiseId("f1").branchId("b1").name("Hamburguesa").stock(10).build();

    @Mock
    private ProductRepository productRepository;

    @InjectMocks
    private UpdateProductNameUseCase useCase;

    @Test
    void actualizaElNombre() {
        when(productRepository.findByIdAndBranch("p1", "f1", "b1")).thenReturn(Mono.just(existing));
        when(productRepository.updateName(any(Product.class)))
                .thenAnswer(invocation -> Mono.just(invocation.getArgument(0)));

        StepVerifier.create(useCase.execute("f1", "b1", "p1", "Doble carne"))
                .expectNextMatches(product -> product.getName().equals("Doble carne") && product.getStock() == 10)
                .verifyComplete();
    }

    @Test
    void fallaSiElProductoNoExiste() {
        when(productRepository.findByIdAndBranch("p1", "f1", "b1")).thenReturn(Mono.empty());

        StepVerifier.create(useCase.execute("f1", "b1", "p1", "Doble carne"))
                .expectErrorMatches(BusinessErrors.is(BusinessErrorMessage.PRODUCT_NOT_FOUND))
                .verify();
    }

    @Test
    void fallaSiElProductoDesapareceAntesDeActualizar() {
        when(productRepository.findByIdAndBranch("p1", "f1", "b1")).thenReturn(Mono.just(existing));
        when(productRepository.updateName(any(Product.class))).thenReturn(Mono.empty());

        StepVerifier.create(useCase.execute("f1", "b1", "p1", "Doble carne"))
                .expectErrorMatches(BusinessErrors.is(BusinessErrorMessage.PRODUCT_NOT_FOUND))
                .verify();
    }
}
