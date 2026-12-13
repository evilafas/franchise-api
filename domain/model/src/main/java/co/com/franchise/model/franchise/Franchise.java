package co.com.franchise.model.franchise;

import lombok.Builder;
import lombok.Value;

import java.util.UUID;

import static co.com.franchise.model.common.DomainValidations.validName;

/**
 * Franquicia. Inmutable: cada cambio devuelve una nueva instancia.
 * El builder se reserva para reconstruir entidades ya persistidas;
 * las entidades nuevas se crean con {@link #create(String)}.
 */
@Value
@Builder(toBuilder = true)
public class Franchise {

    String id;
    String name;

    public static Franchise create(String name) {
        return Franchise.builder()
                .id(UUID.randomUUID().toString())
                .name(validName(name))
                .build();
    }

    public Franchise rename(String newName) {
        return toBuilder().name(validName(newName)).build();
    }
}
