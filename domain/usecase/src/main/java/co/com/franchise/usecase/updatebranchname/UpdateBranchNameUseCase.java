package co.com.franchise.usecase.updatebranchname;

import co.com.franchise.model.branch.Branch;
import co.com.franchise.model.branch.gateways.BranchRepository;
import co.com.franchise.model.exception.BusinessException;
import lombok.RequiredArgsConstructor;
import reactor.core.publisher.Mono;

import static co.com.franchise.model.exception.BusinessErrorMessage.BRANCH_NOT_FOUND;

/**
 * Plus: actualizar el nombre de una sucursal.
 */
@RequiredArgsConstructor
public class UpdateBranchNameUseCase {

    private final BranchRepository branchRepository;

    public Mono<Branch> execute(String franchiseId, String branchId, String newName) {
        return branchRepository.findByIdAndFranchiseId(branchId, franchiseId)
                .switchIfEmpty(Mono.error(() -> new BusinessException(BRANCH_NOT_FOUND)))
                .map(branch -> branch.rename(newName))
                .flatMap(branchRepository::updateName)
                .switchIfEmpty(Mono.error(() -> new BusinessException(BRANCH_NOT_FOUND)));
    }
}
