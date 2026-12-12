package co.com.franchise.mongo.franchise;

import co.com.franchise.model.franchise.Franchise;
import co.com.franchise.model.franchise.gateways.FranchiseRepository;
import co.com.franchise.mongo.helper.AdapterOperations;
import org.reactivecommons.utils.ObjectMapper;
import org.springframework.data.mongodb.core.FindAndModifyOptions;
import org.springframework.data.mongodb.core.ReactiveMongoTemplate;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Mono;

import static co.com.franchise.model.exception.BusinessErrorMessage.FRANCHISE_NAME_DUPLICATED;
import static co.com.franchise.mongo.helper.DuplicateKeyMapper.mapDuplicateTo;
import static org.springframework.data.mongodb.core.query.Criteria.where;
import static org.springframework.data.mongodb.core.query.Query.query;

@Repository
public class FranchiseMongoAdapter
        extends AdapterOperations<Franchise, FranchiseData, String, FranchiseDataRepository>
        implements FranchiseRepository {

    private final ReactiveMongoTemplate template;

    public FranchiseMongoAdapter(FranchiseDataRepository repository, ObjectMapper mapper,
                                 ReactiveMongoTemplate template) {
        super(repository, mapper, FranchiseMongoAdapter::toDomain);
        this.template = template;
    }

    @Override
    public Mono<Franchise> save(Franchise franchise) {
        return super.save(franchise).transform(mapDuplicateTo(FRANCHISE_NAME_DUPLICATED));
    }

    @Override
    public Mono<Franchise> updateName(Franchise franchise) {
        return template.findAndModify(
                        query(where("_id").is(franchise.getId())),
                        new Update().set("name", franchise.getName()),
                        FindAndModifyOptions.options().returnNew(true),
                        FranchiseData.class)
                .map(this::toEntity)
                .transform(mapDuplicateTo(FRANCHISE_NAME_DUPLICATED));
    }

    /** Inserta en lugar de hacer upsert: una franquicia nueva nunca reemplaza otra. */
    @Override
    protected Mono<FranchiseData> saveData(FranchiseData data) {
        return repository.insert(data);
    }

    @Override
    protected FranchiseData toData(Franchise franchise) {
        return FranchiseData.builder()
                .id(franchise.getId())
                .name(franchise.getName())
                .build();
    }

    private static Franchise toDomain(FranchiseData data) {
        return Franchise.builder()
                .id(data.getId())
                .name(data.getName())
                .build();
    }
}
