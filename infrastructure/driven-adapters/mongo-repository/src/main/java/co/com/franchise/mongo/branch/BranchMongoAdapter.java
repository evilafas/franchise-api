package co.com.franchise.mongo.branch;

import co.com.franchise.model.branch.Branch;
import co.com.franchise.model.branch.gateways.BranchRepository;
import co.com.franchise.mongo.helper.AdapterOperations;
import org.reactivecommons.utils.ObjectMapper;
import org.springframework.data.mongodb.core.FindAndModifyOptions;
import org.springframework.data.mongodb.core.ReactiveMongoTemplate;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Mono;

import static co.com.franchise.model.exception.BusinessErrorMessage.BRANCH_NAME_DUPLICATED;
import static co.com.franchise.mongo.helper.DuplicateKeyMapper.mapDuplicateTo;
import static org.springframework.data.mongodb.core.query.Criteria.where;
import static org.springframework.data.mongodb.core.query.Query.query;

@Repository
public class BranchMongoAdapter
        extends AdapterOperations<Branch, BranchData, String, BranchDataRepository>
        implements BranchRepository {

    private final ReactiveMongoTemplate template;

    public BranchMongoAdapter(BranchDataRepository repository, ObjectMapper mapper,
                              ReactiveMongoTemplate template) {
        super(repository, mapper, BranchMongoAdapter::toDomain);
        this.template = template;
    }

    @Override
    public Mono<Branch> save(Branch branch) {
        return super.save(branch).transform(mapDuplicateTo(BRANCH_NAME_DUPLICATED));
    }

    @Override
    public Mono<Branch> findByIdAndFranchiseId(String branchId, String franchiseId) {
        return doQuery(repository.findByIdAndFranchiseId(branchId, franchiseId));
    }

    @Override
    public Mono<Branch> updateName(Branch branch) {
        return template.findAndModify(
                        query(where("_id").is(branch.getId()).and("franchiseId").is(branch.getFranchiseId())),
                        new Update().set("name", branch.getName()),
                        FindAndModifyOptions.options().returnNew(true),
                        BranchData.class)
                .map(this::toEntity)
                .transform(mapDuplicateTo(BRANCH_NAME_DUPLICATED));
    }

    @Override
    protected Mono<BranchData> saveData(BranchData data) {
        return repository.insert(data);
    }

    @Override
    protected BranchData toData(Branch branch) {
        return BranchData.builder()
                .id(branch.getId())
                .franchiseId(branch.getFranchiseId())
                .name(branch.getName())
                .build();
    }

    private static Branch toDomain(BranchData data) {
        return Branch.builder()
                .id(data.getId())
                .franchiseId(data.getFranchiseId())
                .name(data.getName())
                .build();
    }
}
