package co.com.franchise.mongo.franchise;

import co.com.franchise.model.exception.BusinessErrorMessage;
import co.com.franchise.model.exception.BusinessException;
import co.com.franchise.model.franchise.Franchise;
import co.com.franchise.mongo.MongoIntegrationTest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import reactor.test.StepVerifier;

import java.util.function.Predicate;

class FranchiseMongoAdapterTest extends MongoIntegrationTest {

    private FranchiseMongoAdapter adapter;

    @BeforeEach
    void setUp() {
        adapter = new FranchiseMongoAdapter(
                REPOSITORY_FACTORY.getRepository(FranchiseDataRepository.class), MAPPER, TEMPLATE);
    }

    @Test
    void guardaYConsultaUnaFranquicia() {
        Franchise franchise = Franchise.create("Franquicia Norte");

        StepVerifier.create(adapter.save(franchise).then(adapter.findById(franchise.getId())))
                .expectNext(franchise)
                .verifyComplete();
    }

    @Test
    void findByIdDevuelveVacioSiNoExiste() {
        StepVerifier.create(adapter.findById("no-existe")).verifyComplete();
    }

    @Test
    void rechazaNombreDuplicadoSinDistinguirMayusculas() {
        StepVerifier.create(adapter.save(Franchise.create("Franquicia Norte"))
                        .then(adapter.save(Franchise.create("FRANQUICIA norte"))))
                .expectErrorMatches(is(BusinessErrorMessage.FRANCHISE_NAME_DUPLICATED))
                .verify();
    }

    @Test
    void actualizaSoloElNombre() {
        Franchise franchise = Franchise.create("Original");

        StepVerifier.create(adapter.save(franchise).then(adapter.updateName(franchise.rename("Renombrada"))))
                .expectNextMatches(updated -> updated.getId().equals(franchise.getId())
                        && updated.getName().equals("Renombrada"))
                .verifyComplete();
    }

    @Test
    void updateNameDevuelveVacioSiNoExiste() {
        StepVerifier.create(adapter.updateName(Franchise.create("Fantasma"))).verifyComplete();
    }

    @Test
    void updateNameRechazaNombreDeOtraFranquicia() {
        Franchise first = Franchise.create("Primera");
        Franchise second = Franchise.create("Segunda");

        StepVerifier.create(adapter.save(first).then(adapter.save(second))
                        .then(adapter.updateName(second.rename("primera"))))
                .expectErrorMatches(is(BusinessErrorMessage.FRANCHISE_NAME_DUPLICATED))
                .verify();
    }

    private static Predicate<Throwable> is(BusinessErrorMessage expected) {
        return error -> error instanceof BusinessException e && e.getErrorMessage() == expected;
    }
}
