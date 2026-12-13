package co.com.franchise.usecase.addproduct;

import co.com.franchise.model.branch.gateways.BranchRepository;
import co.com.franchise.model.exception.BusinessException;
import co.com.franchise.model.product.Product;
import co.com.franchise.model.product.gateways.ProductRepository;
import lombok.RequiredArgsConstructor;
import reactor.core.publisher.Mono;

import static co.com.franchise.model.exception.BusinessErrorMessage.BRANCH_NOT_FOUND;

/**
 * Criterio 4: agregar un nuevo producto a una sucursal de la franquicia indicada.
 */
@RequiredArgsConstructor
public class AddProductUseCase {

    private final BranchRepository branchRepository;
    private final ProductRepository productRepository;

    public Mono<Product> execute(String franchiseId, String branchId, String name, Integer stock) {
        return branchRepository.findByIdAndFranchiseId(branchId, franchiseId)
                .switchIfEmpty(Mono.error(() -> new BusinessException(BRANCH_NOT_FOUND)))
                .map(branch -> Product.create(branch, name, stock))
                .flatMap(productRepository::save);
    }
}
