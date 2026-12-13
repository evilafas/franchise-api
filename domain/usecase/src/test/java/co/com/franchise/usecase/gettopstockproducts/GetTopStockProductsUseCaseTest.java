package co.com.franchise.usecase.gettopstockproducts;

import co.com.franchise.model.exception.BusinessErrorMessage;
import co.com.franchise.model.franchise.Franchise;
import co.com.franchise.model.franchise.gateways.FranchiseRepository;
import co.com.franchise.model.product.TopStockProduct;
import co.com.franchise.model.product.gateways.ProductRepository;
import co.com.franchise.usecase.BusinessErrors;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class GetTopStockProductsUseCaseTest {

    @Mock
    private FranchiseRepository franchiseRepository;

    @Mock
    private ProductRepository productRepository;

    @InjectMocks
    private GetTopStockProductsUseCase useCase;

    @Test
    void devuelveElProductoConMasStockDeCadaSucursal() {
        TopStockProduct centro = TopStockProduct.builder()
                .branchId("b1").branchName("Centro").productId("p1").productName("Hamburguesa").stock(40).build();
        TopStockProduct norte = TopStockProduct.builder()
                .branchId("b2").branchName("Norte").productId("p7").productName("Helado").stock(85).build();
        when(franchiseRepository.findById("f1"))
                .thenReturn(Mono.just(Franchise.builder().id("f1").name("Franquicia").build()));
        when(productRepository.findTopStockByFranchiseId("f1")).thenReturn(Flux.just(centro, norte));

        StepVerifier.create(useCase.execute("f1"))
                .expectNext(centro, norte)
                .verifyComplete();
    }

    @Test
    void devuelveListaVaciaSiLaFranquiciaNoTieneProductos() {
        when(franchiseRepository.findById("f1"))
                .thenReturn(Mono.just(Franchise.builder().id("f1").name("Franquicia").build()));
        when(productRepository.findTopStockByFranchiseId("f1")).thenReturn(Flux.empty());

        StepVerifier.create(useCase.execute("f1")).verifyComplete();
    }

    @Test
    void fallaSiLaFranquiciaNoExiste() {
        when(franchiseRepository.findById("x")).thenReturn(Mono.empty());

        StepVerifier.create(useCase.execute("x"))
                .expectErrorMatches(BusinessErrors.is(BusinessErrorMessage.FRANCHISE_NOT_FOUND))
                .verify();

        verifyNoInteractions(productRepository);
    }
}
