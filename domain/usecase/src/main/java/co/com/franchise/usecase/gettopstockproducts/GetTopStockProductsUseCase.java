package co.com.franchise.usecase.gettopstockproducts;

import co.com.franchise.model.exception.BusinessException;
import co.com.franchise.model.franchise.gateways.FranchiseRepository;
import co.com.franchise.model.product.TopStockProduct;
import co.com.franchise.model.product.gateways.ProductRepository;
import lombok.RequiredArgsConstructor;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import static co.com.franchise.model.exception.BusinessErrorMessage.FRANCHISE_NOT_FOUND;

/**
 * Criterio 7: el producto con más stock de cada sucursal de una franquicia,
 * indicando a qué sucursal pertenece. Error si la franquicia no existe;
 * lista vacía si existe pero no tiene productos.
 */
@RequiredArgsConstructor
public class GetTopStockProductsUseCase {

    private final FranchiseRepository franchiseRepository;
    private final ProductRepository productRepository;

    public Flux<TopStockProduct> execute(String franchiseId) {
        return franchiseRepository.findById(franchiseId)
                .switchIfEmpty(Mono.error(() -> new BusinessException(FRANCHISE_NOT_FOUND)))
                .flatMapMany(franchise -> productRepository.findTopStockByFranchiseId(franchise.getId()));
    }
}
