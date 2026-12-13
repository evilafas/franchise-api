package co.com.franchise.model.branch.gateways;

import co.com.franchise.model.branch.Branch;
import reactor.core.publisher.Mono;

/**
 * Puerto de persistencia de sucursales.
 */
public interface BranchRepository {

    /**
     * Guarda una sucursal nueva. Emite error BRANCH_NAME_DUPLICATED si la franquicia
     * ya tiene una sucursal con ese nombre.
     */
    Mono<Branch> save(Branch branch);

    /**
     * Busca la sucursal solo si pertenece a la franquicia indicada. Vacío en otro caso.
     */
    Mono<Branch> findByIdAndFranchiseId(String branchId, String franchiseId);

    /**
     * Actualiza solo el nombre, de forma atómica. Vacío si la sucursal no existe en
     * su franquicia; error BRANCH_NAME_DUPLICATED si el nombre ya está en uso.
     */
    Mono<Branch> updateName(Branch branch);
}
