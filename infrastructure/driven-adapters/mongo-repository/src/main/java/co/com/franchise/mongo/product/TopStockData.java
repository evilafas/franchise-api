package co.com.franchise.mongo.product;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Resultado de la agregación del criterio 7.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class TopStockData {

    private String branchId;
    private String branchName;
    private String productId;
    private String productName;
    private int stock;
}
