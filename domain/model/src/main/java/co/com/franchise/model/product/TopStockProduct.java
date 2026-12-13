package co.com.franchise.model.product;

import lombok.Builder;
import lombok.Value;

/**
 * Vista de lectura del criterio 7: el producto con más stock de una sucursal,
 * junto con la sucursal a la que pertenece.
 */
@Value
@Builder
public class TopStockProduct {

    String branchId;
    String branchName;
    String productId;
    String productName;
    int stock;
}
