package co.com.franchise.mongo;

import co.com.franchise.mongo.branch.BranchData;
import co.com.franchise.mongo.config.MongoIndexInitializer;
import co.com.franchise.mongo.franchise.FranchiseData;
import co.com.franchise.mongo.product.ProductData;
import com.mongodb.reactivestreams.client.MongoClient;
import com.mongodb.reactivestreams.client.MongoClients;
import org.junit.jupiter.api.BeforeEach;
import org.reactivecommons.utils.ObjectMapper;
import org.reactivecommons.utils.ObjectMapperImp;
import org.springframework.data.mongodb.core.ReactiveMongoTemplate;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.repository.support.ReactiveMongoRepositoryFactory;
import org.testcontainers.mongodb.MongoDBContainer;
import reactor.core.publisher.Flux;

/**
 * Base de las pruebas de integración: un MongoDB real en Docker (Testcontainers),
 * compartido por todas las clases de prueba y con los mismos índices que producción.
 * Cada prueba arranca con las colecciones vacías.
 */
public abstract class MongoIntegrationTest {

    private static final MongoDBContainer MONGO = new MongoDBContainer("mongo:8.0");

    protected static final ReactiveMongoTemplate TEMPLATE;
    protected static final ReactiveMongoRepositoryFactory REPOSITORY_FACTORY;
    protected static final ObjectMapper MAPPER = new ObjectMapperImp();

    static {
        MONGO.start();
        MongoClient client = MongoClients.create(MONGO.getConnectionString());
        TEMPLATE = new ReactiveMongoTemplate(client, "franchise-test");
        REPOSITORY_FACTORY = new ReactiveMongoRepositoryFactory(TEMPLATE);
        new MongoIndexInitializer(TEMPLATE).afterPropertiesSet();
    }

    @BeforeEach
    void cleanCollections() {
        Flux.concat(
                TEMPLATE.remove(new Query(), FranchiseData.class),
                TEMPLATE.remove(new Query(), BranchData.class),
                TEMPLATE.remove(new Query(), ProductData.class)
        ).blockLast();
    }
}
