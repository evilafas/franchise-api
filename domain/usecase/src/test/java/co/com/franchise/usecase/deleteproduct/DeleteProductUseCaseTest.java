package co.com.franchise.usecase.deleteproduct;

import co.com.franchise.model.exception.BusinessErrorMessage;
import co.com.franchise.model.product.gateways.ProductRepository;
import co.com.franchise.usecase.BusinessErrors;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class DeleteProductUseCaseTest {

    @Mock
    private ProductRepository productRepository;

    @InjectMocks
    private DeleteProductUseCase useCase;

    @Test
    void eliminaElProducto() {
        when(productRepository.delete("p1", "f1", "b1")).thenReturn(Mono.just(true));

        StepVerifier.create(useCase.execute("f1", "b1", "p1")).verifyComplete();
    }

    @Test
    void fallaSiElProductoNoExisteEnLaSucursal() {
        when(productRepository.delete("p1", "f1", "b1")).thenReturn(Mono.just(false));

        StepVerifier.create(useCase.execute("f1", "b1", "p1"))
                .expectErrorMatches(BusinessErrors.is(BusinessErrorMessage.PRODUCT_NOT_FOUND))
                .verify();
    }
}
