package co.com.franchise.usecase.deleteproduct;

import co.com.franchise.model.exception.BusinessException;
import co.com.franchise.model.product.gateways.ProductRepository;
import lombok.RequiredArgsConstructor;
import reactor.core.publisher.Mono;

import static co.com.franchise.model.exception.BusinessErrorMessage.PRODUCT_NOT_FOUND;

/**
 * Criterio 5: eliminar un producto de una sucursal.
 */
@RequiredArgsConstructor
public class DeleteProductUseCase {

    private final ProductRepository productRepository;

    public Mono<Void> execute(String franchiseId, String branchId, String productId) {
        return productRepository.delete(productId, franchiseId, branchId)
                .filter(Boolean::booleanValue)
                .switchIfEmpty(Mono.error(() -> new BusinessException(PRODUCT_NOT_FOUND)))
                .then();
    }
}
