package co.com.franchise.mongo.product;

import co.com.franchise.model.product.Product;
import co.com.franchise.model.product.TopStockProduct;
import co.com.franchise.model.product.gateways.ProductRepository;
import co.com.franchise.mongo.branch.BranchData;
import co.com.franchise.mongo.helper.AdapterOperations;
import org.reactivecommons.utils.ObjectMapper;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.FindAndModifyOptions;
import org.springframework.data.mongodb.core.ReactiveMongoTemplate;
import org.springframework.data.mongodb.core.aggregation.Aggregation;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import static co.com.franchise.model.exception.BusinessErrorMessage.PRODUCT_NAME_DUPLICATED;
import static co.com.franchise.mongo.helper.DuplicateKeyMapper.mapDuplicateTo;
import static org.springframework.data.domain.Sort.Direction.ASC;
import static org.springframework.data.domain.Sort.Direction.DESC;
import static org.springframework.data.mongodb.core.aggregation.Aggregation.group;
import static org.springframework.data.mongodb.core.aggregation.Aggregation.lookup;
import static org.springframework.data.mongodb.core.aggregation.Aggregation.match;
import static org.springframework.data.mongodb.core.aggregation.Aggregation.project;
import static org.springframework.data.mongodb.core.aggregation.Aggregation.sort;
import static org.springframework.data.mongodb.core.aggregation.Aggregation.unwind;
import static org.springframework.data.mongodb.core.query.Criteria.where;
import static org.springframework.data.mongodb.core.query.Query.query;

@Repository
public class ProductMongoAdapter
        extends AdapterOperations<Product, ProductData, String, ProductDataRepository>
        implements ProductRepository {

    private final ReactiveMongoTemplate template;

    public ProductMongoAdapter(ProductDataRepository repository, ObjectMapper mapper,
                               ReactiveMongoTemplate template) {
        super(repository, mapper, ProductMongoAdapter::toDomain);
        this.template = template;
    }

    @Override
    public Mono<Product> save(Product product) {
        return super.save(product).transform(mapDuplicateTo(PRODUCT_NAME_DUPLICATED));
    }

    @Override
    public Mono<Product> findByIdAndBranch(String productId, String franchiseId, String branchId) {
        return doQuery(repository.findByIdAndFranchiseIdAndBranchId(productId, franchiseId, branchId));
    }

    @Override
    public Mono<Product> updateName(Product product) {
        return update(product, new Update().set("name", product.getName()))
                .transform(mapDuplicateTo(PRODUCT_NAME_DUPLICATED));
    }

    @Override
    public Mono<Product> updateStock(Product product) {
        return update(product, new Update().set("stock", product.getStock()));
    }

    @Override
    public Mono<Boolean> delete(String productId, String franchiseId, String branchId) {
        return template.remove(byOwner(productId, franchiseId, branchId), ProductData.class)
                .map(result -> result.getDeletedCount() > 0);
    }

    /**
     * Criterio 7, resuelto en una sola agregación dentro de MongoDB:
     * <ol>
     *   <li>filtra los productos de la franquicia (usa el índice ix_product_top_stock),</li>
     *   <li>los ordena por sucursal, stock descendente y nombre (desempate determinista),</li>
     *   <li>toma el primero de cada sucursal,</li>
     *   <li>trae el nombre de la sucursal y ordena el resultado por ese nombre.</li>
     * </ol>
     */
    @Override
    public Flux<TopStockProduct> findTopStockByFranchiseId(String franchiseId) {
        Aggregation aggregation = Aggregation.newAggregation(
                match(where("franchiseId").is(franchiseId)),
                sort(Sort.by(ASC, "branchId").and(Sort.by(DESC, "stock")).and(Sort.by(ASC, "name"))),
                group("branchId")
                        .first("_id").as("productId")
                        .first("name").as("productName")
                        .first("stock").as("stock"),
                lookup(BranchData.COLLECTION, "_id", "_id", "branch"),
                unwind("branch"),
                project("productId", "productName", "stock")
                        .and("_id").as("branchId")
                        .and("branch.name").as("branchName")
                        .andExclude("_id"),
                sort(Sort.by(ASC, "branchName").and(Sort.by(ASC, "branchId"))));

        return template.aggregate(aggregation, ProductData.COLLECTION, TopStockData.class)
                .map(ProductMongoAdapter::toTopStockProduct);
    }

    private Mono<Product> update(Product product, Update update) {
        return template.findAndModify(
                        byOwner(product.getId(), product.getFranchiseId(), product.getBranchId()),
                        update,
                        FindAndModifyOptions.options().returnNew(true),
                        ProductData.class)
                .map(this::toEntity);
    }

    private static Query byOwner(String productId, String franchiseId, String branchId) {
        return query(where("_id").is(productId)
                .and("franchiseId").is(franchiseId)
                .and("branchId").is(branchId));
    }

    @Override
    protected Mono<ProductData> saveData(ProductData data) {
        return repository.insert(data);
    }

    @Override
    protected ProductData toData(Product product) {
        return ProductData.builder()
                .id(product.getId())
                .franchiseId(product.getFranchiseId())
                .branchId(product.getBranchId())
                .name(product.getName())
                .stock(product.getStock())
                .build();
    }

    private static Product toDomain(ProductData data) {
        return Product.builder()
                .id(data.getId())
                .franchiseId(data.getFranchiseId())
                .branchId(data.getBranchId())
                .name(data.getName())
                .stock(data.getStock())
                .build();
    }

    private static TopStockProduct toTopStockProduct(TopStockData data) {
        return TopStockProduct.builder()
                .branchId(data.getBranchId())
                .branchName(data.getBranchName())
                .productId(data.getProductId())
                .productName(data.getProductName())
                .stock(data.getStock())
                .build();
    }
}
