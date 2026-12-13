package co.com.franchise.usecase.updateproductstock;

import co.com.franchise.model.exception.BusinessException;
import co.com.franchise.model.product.Product;
import co.com.franchise.model.product.gateways.ProductRepository;
import lombok.RequiredArgsConstructor;
import reactor.core.publisher.Mono;

import static co.com.franchise.model.exception.BusinessErrorMessage.PRODUCT_NOT_FOUND;

/**
 * Criterio 6: modificar el stock de un producto (valor absoluto).
 */
@RequiredArgsConstructor
public class UpdateProductStockUseCase {

    private final ProductRepository productRepository;

    public Mono<Product> execute(String franchiseId, String branchId, String productId, Integer stock) {
        return productRepository.findByIdAndBranch(productId, franchiseId, branchId)
                .switchIfEmpty(Mono.error(() -> new BusinessException(PRODUCT_NOT_FOUND)))
                .map(product -> product.withStock(stock))
                .flatMap(productRepository::updateStock)
                .switchIfEmpty(Mono.error(() -> new BusinessException(PRODUCT_NOT_FOUND)));
    }
}
