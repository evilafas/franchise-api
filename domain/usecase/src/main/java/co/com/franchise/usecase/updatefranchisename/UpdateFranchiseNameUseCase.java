package co.com.franchise.usecase.updatefranchisename;

import co.com.franchise.model.exception.BusinessException;
import co.com.franchise.model.franchise.Franchise;
import co.com.franchise.model.franchise.gateways.FranchiseRepository;
import lombok.RequiredArgsConstructor;
import reactor.core.publisher.Mono;

import static co.com.franchise.model.exception.BusinessErrorMessage.FRANCHISE_NOT_FOUND;

/**
 * Plus: actualizar el nombre de una franquicia.
 */
@RequiredArgsConstructor
public class UpdateFranchiseNameUseCase {

    private final FranchiseRepository franchiseRepository;

    public Mono<Franchise> execute(String franchiseId, String newName) {
        return franchiseRepository.findById(franchiseId)
                .switchIfEmpty(Mono.error(() -> new BusinessException(FRANCHISE_NOT_FOUND)))
                .map(franchise -> franchise.rename(newName))
                .flatMap(franchiseRepository::updateName)
                .switchIfEmpty(Mono.error(() -> new BusinessException(FRANCHISE_NOT_FOUND)));
    }
}
