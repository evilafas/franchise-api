package co.com.franchise.mongo.product;

import org.springframework.data.mongodb.repository.ReactiveMongoRepository;
import org.springframework.data.repository.query.ReactiveQueryByExampleExecutor;
import reactor.core.publisher.Mono;

public interface ProductDataRepository extends ReactiveMongoRepository<ProductData, String>,
        ReactiveQueryByExampleExecutor<ProductData> {

    Mono<ProductData> findByIdAndFranchiseIdAndBranchId(String id, String franchiseId, String branchId);
}
