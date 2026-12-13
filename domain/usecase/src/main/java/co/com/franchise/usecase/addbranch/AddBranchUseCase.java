package co.com.franchise.usecase.addbranch;

import co.com.franchise.model.branch.Branch;
import co.com.franchise.model.branch.gateways.BranchRepository;
import co.com.franchise.model.exception.BusinessException;
import co.com.franchise.model.franchise.gateways.FranchiseRepository;
import lombok.RequiredArgsConstructor;
import reactor.core.publisher.Mono;

import static co.com.franchise.model.exception.BusinessErrorMessage.FRANCHISE_NOT_FOUND;

/**
 * Criterio 3: agregar una nueva sucursal a una franquicia existente.
 */
@RequiredArgsConstructor
public class AddBranchUseCase {

    private final FranchiseRepository franchiseRepository;
    private final BranchRepository branchRepository;

    public Mono<Branch> execute(String franchiseId, String name) {
        return franchiseRepository.findById(franchiseId)
                .switchIfEmpty(Mono.error(() -> new BusinessException(FRANCHISE_NOT_FOUND)))
                .map(franchise -> Branch.create(franchise.getId(), name))
                .flatMap(branchRepository::save);
    }
}
