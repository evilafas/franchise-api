package co.com.franchise.mongo.franchise;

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
@Document(collection = FranchiseData.COLLECTION)
public class FranchiseData {

    public static final String COLLECTION = "franchises";

    @Id
    private String id;
    private String name;
}
