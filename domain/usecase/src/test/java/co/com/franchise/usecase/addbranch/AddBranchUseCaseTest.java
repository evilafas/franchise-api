package co.com.franchise.usecase.addbranch;

import co.com.franchise.model.branch.Branch;
import co.com.franchise.model.branch.gateways.BranchRepository;
import co.com.franchise.model.exception.BusinessErrorMessage;
import co.com.franchise.model.franchise.Franchise;
import co.com.franchise.model.franchise.gateways.FranchiseRepository;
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
class AddBranchUseCaseTest {

    @Mock
    private FranchiseRepository franchiseRepository;

    @Mock
    private BranchRepository branchRepository;

    @InjectMocks
    private AddBranchUseCase useCase;

    @Test
    void agregaLaSucursalALaFranquicia() {
        when(franchiseRepository.findById("f1"))
                .thenReturn(Mono.just(Franchise.builder().id("f1").name("Franquicia").build()));
        when(branchRepository.save(any(Branch.class)))
                .thenAnswer(invocation -> Mono.just(invocation.getArgument(0)));

        StepVerifier.create(useCase.execute("f1", "Centro"))
                .expectNextMatches(branch -> branch.getFranchiseId().equals("f1")
                        && branch.getName().equals("Centro")
                        && !branch.getId().isBlank())
                .verifyComplete();
    }

    @Test
    void fallaSiLaFranquiciaNoExiste() {
        when(franchiseRepository.findById("x")).thenReturn(Mono.empty());

        StepVerifier.create(useCase.execute("x", "Centro"))
                .expectErrorMatches(BusinessErrors.is(BusinessErrorMessage.FRANCHISE_NOT_FOUND))
                .verify();

        verifyNoInteractions(branchRepository);
    }
}
