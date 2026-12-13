package co.com.franchise.mongo.product;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = ProductData.COLLECTION)
public class ProductData {

    public static final String COLLECTION = "products";

    @Id
    private String id;
    private String franchiseId;
    private String branchId;
    private String name;
    private int stock;
}
