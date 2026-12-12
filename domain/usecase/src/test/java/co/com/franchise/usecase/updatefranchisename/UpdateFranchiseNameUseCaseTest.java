package co.com.franchise.usecase.updatefranchisename;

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
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UpdateFranchiseNameUseCaseTest {

    private final Franchise existing = Franchise.builder().id("f1").name("Viejo").build();

    @Mock
    private FranchiseRepository franchiseRepository;

    @InjectMocks
    private UpdateFranchiseNameUseCase useCase;

    @Test
    void actualizaElNombre() {
        when(franchiseRepository.findById("f1")).thenReturn(Mono.just(existing));
        when(franchiseRepository.updateName(any(Franchise.class)))
                .thenAnswer(invocation -> Mono.just(invocation.getArgument(0)));

        StepVerifier.create(useCase.execute("f1", " Nuevo "))
                .expectNextMatches(franchise -> franchise.getId().equals("f1")
                        && franchise.getName().equals("Nuevo"))
                .verifyComplete();
    }

    @Test
    void fallaSiLaFranquiciaNoExiste() {
        when(franchiseRepository.findById("x")).thenReturn(Mono.empty());

        StepVerifier.create(useCase.execute("x", "Nuevo"))
                .expectErrorMatches(BusinessErrors.is(BusinessErrorMessage.FRANCHISE_NOT_FOUND))
                .verify();

        verify(franchiseRepository, never()).updateName(any());
    }

    @Test
    void fallaSiLaFranquiciaDesapareceAntesDeActualizar() {
        when(franchiseRepository.findById("f1")).thenReturn(Mono.just(existing));
        when(franchiseRepository.updateName(any(Franchise.class))).thenReturn(Mono.empty());

        StepVerifier.create(useCase.execute("f1", "Nuevo"))
                .expectErrorMatches(BusinessErrors.is(BusinessErrorMessage.FRANCHISE_NOT_FOUND))
                .verify();
    }

    @Test
    void rechazaNombreInvalido() {
        when(franchiseRepository.findById("f1")).thenReturn(Mono.just(existing));

        StepVerifier.create(useCase.execute("f1", "  "))
                .expectErrorMatches(BusinessErrors.is(BusinessErrorMessage.INVALID_NAME))
                .verify();

        verify(franchiseRepository, never()).updateName(any());
    }
}
