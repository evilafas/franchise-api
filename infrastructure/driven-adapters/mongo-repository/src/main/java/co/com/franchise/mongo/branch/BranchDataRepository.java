package co.com.franchise.mongo.branch;

import org.springframework.data.mongodb.repository.ReactiveMongoRepository;
import org.springframework.data.repository.query.ReactiveQueryByExampleExecutor;
import reactor.core.publisher.Mono;

public interface BranchDataRepository extends ReactiveMongoRepository<BranchData, String>,
        ReactiveQueryByExampleExecutor<BranchData> {

    Mono<BranchData> findByIdAndFranchiseId(String id, String franchiseId);
}
