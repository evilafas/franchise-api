package co.com.franchise.usecase.updateproductname;

import co.com.franchise.model.exception.BusinessException;
import co.com.franchise.model.product.Product;
import co.com.franchise.model.product.gateways.ProductRepository;
import lombok.RequiredArgsConstructor;
import reactor.core.publisher.Mono;

import static co.com.franchise.model.exception.BusinessErrorMessage.PRODUCT_NOT_FOUND;

/**
 * Plus: actualizar el nombre de un producto.
 */
@RequiredArgsConstructor
public class UpdateProductNameUseCase {

    private final ProductRepository productRepository;

    public Mono<Product> execute(String franchiseId, String branchId, String productId, String newName) {
        return productRepository.findByIdAndBranch(productId, franchiseId, branchId)
                .switchIfEmpty(Mono.error(() -> new BusinessException(PRODUCT_NOT_FOUND)))
                .map(product -> product.rename(newName))
                .flatMap(productRepository::updateName)
                .switchIfEmpty(Mono.error(() -> new BusinessException(PRODUCT_NOT_FOUND)));
    }
}
