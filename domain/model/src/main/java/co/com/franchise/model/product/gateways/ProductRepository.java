package co.com.franchise.model.product.gateways;

import co.com.franchise.model.product.Product;
import co.com.franchise.model.product.TopStockProduct;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

/**
 * Puerto de persistencia de productos.
 */
public interface ProductRepository {

    /**
     * Guarda un producto nuevo. Emite error PRODUCT_NAME_DUPLICATED si la sucursal
     * ya tiene un producto con ese nombre.
     */
    Mono<Product> save(Product product);

    /**
     * Busca el producto solo si pertenece a la sucursal y franquicia indicadas. Vacío en otro caso.
     */
    Mono<Product> findByIdAndBranch(String productId, String franchiseId, String branchId);

    /**
     * Actualiza solo el nombre, de forma atómica. Vacío si el producto ya no existe;
     * error PRODUCT_NAME_DUPLICATED si el nombre ya está en uso en la sucursal.
     */
    Mono<Product> updateName(Product product);

    /**
     * Actualiza solo el stock, de forma atómica. Vacío si el producto ya no existe.
     */
    Mono<Product> updateStock(Product product);

    /**
     * Elimina el producto de su sucursal. Emite true si lo eliminó y false si no existía.
     */
    Mono<Boolean> delete(String productId, String franchiseId, String branchId);

    /**
     * Para cada sucursal de la franquicia, el producto con más stock. En empate gana
     * el nombre alfabéticamente menor; las sucursales sin productos no aparecen.
     */
    Flux<TopStockProduct> findTopStockByFranchiseId(String franchiseId);
}
