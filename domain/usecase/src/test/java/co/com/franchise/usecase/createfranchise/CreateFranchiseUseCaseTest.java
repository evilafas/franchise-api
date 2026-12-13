package co.com.franchise.usecase.createfranchise;

import co.com.franchise.model.exception.BusinessErrorMessage;
import co.com.franchise.model.exception.BusinessException;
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
class CreateFranchiseUseCaseTest {

    @Mock
    private FranchiseRepository franchiseRepository;

    @InjectMocks
    private CreateFranchiseUseCase useCase;

    @Test
    void creaLaFranquiciaConNombreNormalizado() {
        when(franchiseRepository.save(any(Franchise.class)))
                .thenAnswer(invocation -> Mono.just(invocation.getArgument(0)));

        StepVerifier.create(useCase.execute("  Franquicia Sur "))
                .expectNextMatches(franchise -> franchise.getName().equals("Franquicia Sur")
                        && !franchise.getId().isBlank())
                .verifyComplete();
    }

    @Test
    void rechazaNombreInvalidoSinTocarLaBaseDeDatos() {
        StepVerifier.create(useCase.execute(""))
                .expectErrorMatches(BusinessErrors.is(BusinessErrorMessage.INVALID_NAME))
                .verify();

        verifyNoInteractions(franchiseRepository);
    }

    @Test
    void propagaElErrorDeNombreDuplicado() {
        when(franchiseRepository.save(any(Franchise.class))).thenReturn(Mono.error(
                new BusinessException(BusinessErrorMessage.FRANCHISE_NAME_DUPLICATED)));

        StepVerifier.create(useCase.execute("Repetida"))
                .expectErrorMatches(BusinessErrors.is(BusinessErrorMessage.FRANCHISE_NAME_DUPLICATED))
                .verify();
    }
}
