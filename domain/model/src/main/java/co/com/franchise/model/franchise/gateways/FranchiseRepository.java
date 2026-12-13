package co.com.franchise.model.franchise.gateways;

import co.com.franchise.model.franchise.Franchise;
import reactor.core.publisher.Mono;

/**
 * Puerto de persistencia de franquicias.
 */
public interface FranchiseRepository {

    /**
     * Guarda una franquicia nueva. Emite error FRANCHISE_NAME_DUPLICATED si el nombre ya existe.
     */
    Mono<Franchise> save(Franchise franchise);

    /**
     * Busca por id. Vacío si no existe.
     */
    Mono<Franchise> findById(String id);

    /**
     * Actualiza solo el nombre, de forma atómica. Vacío si la franquicia no existe;
     * error FRANCHISE_NAME_DUPLICATED si el nombre ya está en uso.
     */
    Mono<Franchise> updateName(Franchise franchise);
}
