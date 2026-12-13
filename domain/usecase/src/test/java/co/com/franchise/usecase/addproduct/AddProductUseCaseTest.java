package co.com.franchise.usecase.addproduct;

import co.com.franchise.model.branch.Branch;
import co.com.franchise.model.branch.gateways.BranchRepository;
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
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AddProductUseCaseTest {

    private final Branch branch = Branch.builder().id("b1").franchiseId("f1").name("Centro").build();

    @Mock
    private BranchRepository branchRepository;

    @Mock
    private ProductRepository productRepository;

    @InjectMocks
    private AddProductUseCase useCase;

    @Test
    void agregaElProductoALaSucursal() {
        when(branchRepository.findByIdAndFranchiseId("b1", "f1")).thenReturn(Mono.just(branch));
        when(productRepository.save(any(Product.class)))
                .thenAnswer(invocation -> Mono.just(invocation.getArgument(0)));

        StepVerifier.create(useCase.execute("f1", "b1", "Hamburguesa", 15))
                .expectNextMatches(product -> product.getBranchId().equals("b1")
                        && product.getFranchiseId().equals("f1")
                        && product.getName().equals("Hamburguesa")
                        && product.getStock() == 15)
                .verifyComplete();
    }

    @Test
    void fallaSiLaSucursalNoExisteEnLaFranquicia() {
        when(branchRepository.findByIdAndFranchiseId("b1", "f1")).thenReturn(Mono.empty());

        StepVerifier.create(useCase.execute("f1", "b1", "Hamburguesa", 15))
                .expectErrorMatches(BusinessErrors.is(BusinessErrorMessage.BRANCH_NOT_FOUND))
                .verify();

        verifyNoInteractions(productRepository);
    }

    @Test
    void rechazaStockInvalido() {
        when(branchRepository.findByIdAndFranchiseId("b1", "f1")).thenReturn(Mono.just(branch));

        StepVerifier.create(useCase.execute("f1", "b1", "Hamburguesa", -1))
                .expectErrorMatches(BusinessErrors.is(BusinessErrorMessage.INVALID_STOCK))
                .verify();

        verifyNoInteractions(productRepository);
    }
}
