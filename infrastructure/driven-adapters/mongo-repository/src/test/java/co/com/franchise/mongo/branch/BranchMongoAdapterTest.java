package co.com.franchise.mongo.branch;

import co.com.franchise.model.branch.Branch;
import co.com.franchise.model.exception.BusinessErrorMessage;
import co.com.franchise.model.exception.BusinessException;
import co.com.franchise.mongo.MongoIntegrationTest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import reactor.test.StepVerifier;

import java.util.function.Predicate;

class BranchMongoAdapterTest extends MongoIntegrationTest {

    private BranchMongoAdapter adapter;

    @BeforeEach
    void setUp() {
        adapter = new BranchMongoAdapter(
                REPOSITORY_FACTORY.getRepository(BranchDataRepository.class), MAPPER, TEMPLATE);
    }

    @Test
    void guardaYConsultaLaSucursalDentroDeSuFranquicia() {
        Branch branch = Branch.create("f1", "Centro");

        StepVerifier.create(adapter.save(branch).then(adapter.findByIdAndFranchiseId(branch.getId(), "f1")))
                .expectNext(branch)
                .verifyComplete();
    }

    @Test
    void noEncuentraLaSucursalDesdeOtraFranquicia() {
        Branch branch = Branch.create("f1", "Centro");

        StepVerifier.create(adapter.save(branch).then(adapter.findByIdAndFranchiseId(branch.getId(), "f2")))
                .verifyComplete();
    }

    @Test
    void rechazaNombreDuplicadoEnLaMismaFranquicia() {
        StepVerifier.create(adapter.save(Branch.create("f1", "Centro"))
                        .then(adapter.save(Branch.create("f1", "centro"))))
                .expectErrorMatches(is(BusinessErrorMessage.BRANCH_NAME_DUPLICATED))
                .verify();
    }

    @Test
    void permiteElMismoNombreEnFranquiciasDistintas() {
        StepVerifier.create(adapter.save(Branch.create("f1", "Centro"))
                        .then(adapter.save(Branch.create("f2", "Centro"))))
                .expectNextMatches(branch -> branch.getFranchiseId().equals("f2"))
                .verifyComplete();
    }

    @Test
    void actualizaElNombre() {
        Branch branch = Branch.create("f1", "Centro");

        StepVerifier.create(adapter.save(branch).then(adapter.updateName(branch.rename("Norte"))))
                .expectNextMatches(updated -> updated.getName().equals("Norte")
                        && updated.getFranchiseId().equals("f1"))
                .verifyComplete();
    }

    @Test
    void updateNameNoModificaSucursalesDeOtraFranquicia() {
        Branch branch = Branch.create("f1", "Centro");
        Branch impostor = branch.toBuilder().franchiseId("f2").name("Hackeada").build();

        StepVerifier.create(adapter.save(branch).then(adapter.updateName(impostor)))
                .verifyComplete();
        StepVerifier.create(adapter.findByIdAndFranchiseId(branch.getId(), "f1"))
                .expectNextMatches(stored -> stored.getName().equals("Centro"))
                .verifyComplete();
    }

    @Test
    void updateNameRechazaNombreDuplicado() {
        Branch centro = Branch.create("f1", "Centro");
        Branch norte = Branch.create("f1", "Norte");

        StepVerifier.create(adapter.save(centro).then(adapter.save(norte))
                        .then(adapter.updateName(norte.rename("CENTRO"))))
                .expectErrorMatches(is(BusinessErrorMessage.BRANCH_NAME_DUPLICATED))
                .verify();
    }

    private static Predicate<Throwable> is(BusinessErrorMessage expected) {
        return error -> error instanceof BusinessException e && e.getErrorMessage() == expected;
    }
}
