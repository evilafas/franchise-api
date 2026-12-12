package co.com.franchise.model.product;

import co.com.franchise.model.branch.Branch;
import lombok.Builder;
import lombok.Value;

import java.util.UUID;

import static co.com.franchise.model.common.DomainValidations.validName;
import static co.com.franchise.model.common.DomainValidations.validStock;

/**
 * Producto ofertado en una sucursal. Guarda también el id de la franquicia
 * para resolver consultas por franquicia sin cruzar colecciones. Inmutable.
 */
@Value
@Builder(toBuilder = true)
public class Product {

    String id;
    String franchiseId;
    String branchId;
    String name;
    int stock;

    /**
     * Crea un producto dentro de una sucursal existente; los ids de franquicia
     * y sucursal salen de la propia sucursal para que no puedan quedar inconsistentes.
     */
    public static Product create(Branch branch, String name, Integer stock) {
        return Product.builder()
                .id(UUID.randomUUID().toString())
                .franchiseId(branch.getFranchiseId())
                .branchId(branch.getId())
                .name(validName(name))
                .stock(validStock(stock))
                .build();
    }

    public Product rename(String newName) {
        return toBuilder().name(validName(newName)).build();
    }

    public Product withStock(Integer newStock) {
        return toBuilder().stock(validStock(newStock)).build();
    }
}
