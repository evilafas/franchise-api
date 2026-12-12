package co.com.franchise.usecase.updatebranchname;

import co.com.franchise.model.branch.Branch;
import co.com.franchise.model.branch.gateways.BranchRepository;
import co.com.franchise.model.exception.BusinessErrorMessage;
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
class UpdateBranchNameUseCaseTest {

    private final Branch existing = Branch.builder().id("b1").franchiseId("f1").name("Centro").build();

    @Mock
    private BranchRepository branchRepository;

    @InjectMocks
    private UpdateBranchNameUseCase useCase;

    @Test
    void actualizaElNombre() {
        when(branchRepository.findByIdAndFranchiseId("b1", "f1")).thenReturn(Mono.just(existing));
        when(branchRepository.updateName(any(Branch.class)))
                .thenAnswer(invocation -> Mono.just(invocation.getArgument(0)));

        StepVerifier.create(useCase.execute("f1", "b1", "Norte"))
                .expectNextMatches(branch -> branch.getName().equals("Norte")
                        && branch.getId().equals("b1"))
                .verifyComplete();
    }

    @Test
    void fallaSiLaSucursalNoPerteneceALaFranquicia() {
        when(branchRepository.findByIdAndFranchiseId("b1", "otra")).thenReturn(Mono.empty());

        StepVerifier.create(useCase.execute("otra", "b1", "Norte"))
                .expectErrorMatches(BusinessErrors.is(BusinessErrorMessage.BRANCH_NOT_FOUND))
                .verify();

        verify(branchRepository, never()).updateName(any());
    }

    @Test
    void fallaSiLaSucursalDesapareceAntesDeActualizar() {
        when(branchRepository.findByIdAndFranchiseId("b1", "f1")).thenReturn(Mono.just(existing));
        when(branchRepository.updateName(any(Branch.class))).thenReturn(Mono.empty());

        StepVerifier.create(useCase.execute("f1", "b1", "Norte"))
                .expectErrorMatches(BusinessErrors.is(BusinessErrorMessage.BRANCH_NOT_FOUND))
                .verify();
    }
}
