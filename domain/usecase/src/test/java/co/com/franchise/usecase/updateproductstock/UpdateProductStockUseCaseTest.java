package co.com.franchise.usecase.updateproductstock;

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
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UpdateProductStockUseCaseTest {

    private final Product existing = Product.builder()
            .id("p1").franchiseId("f1").branchId("b1").name("Hamburguesa").stock(10).build();

    @Mock
    private ProductRepository productRepository;

    @InjectMocks
    private UpdateProductStockUseCase useCase;

    @Test
    void actualizaElStock() {
        when(productRepository.findByIdAndBranch("p1", "f1", "b1")).thenReturn(Mono.just(existing));
        when(productRepository.updateStock(any(Product.class)))
                .thenAnswer(invocation -> Mono.just(invocation.getArgument(0)));

        StepVerifier.create(useCase.execute("f1", "b1", "p1", 99))
                .expectNextMatches(product -> product.getStock() == 99 && product.getId().equals("p1"))
                .verifyComplete();
    }

    @Test
    void fallaSiElProductoNoExiste() {
        when(productRepository.findByIdAndBranch("p1", "f1", "b1")).thenReturn(Mono.empty());

        StepVerifier.create(useCase.execute("f1", "b1", "p1", 99))
                .expectErrorMatches(BusinessErrors.is(BusinessErrorMessage.PRODUCT_NOT_FOUND))
                .verify();
    }

    @Test
    void rechazaStockInvalidoSinActualizar() {
        when(productRepository.findByIdAndBranch("p1", "f1", "b1")).thenReturn(Mono.just(existing));

        StepVerifier.create(useCase.execute("f1", "b1", "p1", null))
                .expectErrorMatches(BusinessErrors.is(BusinessErrorMessage.INVALID_STOCK))
                .verify();

        verify(productRepository, never()).updateStock(any());
    }

    @Test
    void fallaSiElProductoDesapareceAntesDeActualizar() {
        when(productRepository.findByIdAndBranch("p1", "f1", "b1")).thenReturn(Mono.just(existing));
        when(productRepository.updateStock(any(Product.class))).thenReturn(Mono.empty());

        StepVerifier.create(useCase.execute("f1", "b1", "p1", 5))
                .expectErrorMatches(BusinessErrors.is(BusinessErrorMessage.PRODUCT_NOT_FOUND))
                .verify();
    }
}
