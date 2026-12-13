package co.com.franchise.api.dto;

import co.com.franchise.model.product.TopStockProduct;

/**
 * Elemento de la respuesta del criterio 7: el producto con más stock de una sucursal
 * y la sucursal a la que pertenece.
 */
public record TopStockProductResponse(String branchId, String branchName,
                                      String productId, String productName, int stock) {

    public static TopStockProductResponse from(TopStockProduct top) {
        return new TopStockProductResponse(top.getBranchId(), top.getBranchName(),
                top.getProductId(), top.getProductName(), top.getStock());
    }
}
