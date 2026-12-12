package co.com.franchise.mongo.franchise;

import org.springframework.data.mongodb.repository.ReactiveMongoRepository;
import org.springframework.data.repository.query.ReactiveQueryByExampleExecutor;

public interface FranchiseDataRepository extends ReactiveMongoRepository<FranchiseData, String>,
        ReactiveQueryByExampleExecutor<FranchiseData> {
}
