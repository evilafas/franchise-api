package co.com.franchise.model.branch;

import lombok.Builder;
import lombok.Value;

import java.util.UUID;

import static co.com.franchise.model.common.DomainValidations.validId;
import static co.com.franchise.model.common.DomainValidations.validName;

/**
 * Sucursal de una franquicia. Inmutable.
 */
@Value
@Builder(toBuilder = true)
public class Branch {

    String id;
    String franchiseId;
    String name;

    public static Branch create(String franchiseId, String name) {
        return Branch.builder()
                .id(UUID.randomUUID().toString())
                .franchiseId(validId(franchiseId))
                .name(validName(name))
                .build();
    }

    public Branch rename(String newName) {
        return toBuilder().name(validName(newName)).build();
    }
}
