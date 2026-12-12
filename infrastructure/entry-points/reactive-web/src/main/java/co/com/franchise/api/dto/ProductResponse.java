package co.com.franchise.api.dto;

import co.com.franchise.model.product.Product;

public record ProductResponse(String id, String franchiseId, String branchId, String name, int stock) {

    public static ProductResponse from(Product product) {
        return new ProductResponse(product.getId(), product.getFranchiseId(), product.getBranchId(),
                product.getName(), product.getStock());
    }
}
