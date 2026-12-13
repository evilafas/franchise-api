package co.com.franchise.mongo.config;

import co.com.franchise.mongo.branch.BranchData;
import co.com.franchise.mongo.franchise.FranchiseData;
import co.com.franchise.mongo.product.ProductData;
import lombok.RequiredArgsConstructor;
import lombok.extern.java.Log;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.ReactiveMongoTemplate;
import org.springframework.data.mongodb.core.index.Index;
import org.springframework.data.mongodb.core.query.Collation;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Flux;

import java.time.Duration;

/**
 * Crea los índices al arrancar. La operación es idempotente: si el índice ya
 * existe con la misma definición, Mongo no hace nada.
 *
 * <p>Los índices únicos usan una collation de fuerza 2 (secondary), que compara
 * sin distinguir mayúsculas ni minúsculas: "Centro" y "centro" chocan.
 */
@Log
@Component
@RequiredArgsConstructor
public class MongoIndexInitializer implements InitializingBean {

    static final Collation CASE_INSENSITIVE = Collation.of("es").strength(Collation.ComparisonLevel.secondary());

    private final ReactiveMongoTemplate template;

    @Override
    public void afterPropertiesSet() {
        createIndexes().then().block(Duration.ofSeconds(30));
    }

    public Flux<String> createIndexes() {
        return Flux.concat(
                template.indexOps(FranchiseData.COLLECTION).createIndex(new Index()
                        .named("ux_franchise_name")
                        .on("name", Sort.Direction.ASC)
                        .unique()
                        .collation(CASE_INSENSITIVE)),
                template.indexOps(BranchData.COLLECTION).createIndex(new Index()
                        .named("ux_branch_franchise_name")
                        .on("franchiseId", Sort.Direction.ASC)
                        .on("name", Sort.Direction.ASC)
                        .unique()
                        .collation(CASE_INSENSITIVE)),
                template.indexOps(ProductData.COLLECTION).createIndex(new Index()
                        .named("ux_product_branch_name")
                        .on("branchId", Sort.Direction.ASC)
                        .on("name", Sort.Direction.ASC)
                        .unique()
                        .collation(CASE_INSENSITIVE)),
                // Respalda la agregación del criterio 7: filtra por franquicia y ordena
                // por sucursal y stock sin tener que ordenar en memoria.
                template.indexOps(ProductData.COLLECTION).createIndex(new Index()
                        .named("ix_product_top_stock")
                        .on("franchiseId", Sort.Direction.ASC)
                        .on("branchId", Sort.Direction.ASC)
                        .on("stock", Sort.Direction.DESC)
                        .on("name", Sort.Direction.ASC))
        ).doOnNext(name -> log.info("Índice MongoDB listo: " + name));
    }
}
