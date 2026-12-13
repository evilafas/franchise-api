package co.com.franchise.mongo.branch;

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
@Document(collection = BranchData.COLLECTION)
public class BranchData {

    public static final String COLLECTION = "branches";

    @Id
    private String id;
    private String franchiseId;
    private String name;
}
