package co.com.franchise.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Producto nuevo de una sucursal")
public record ProductRequest(
        @Schema(example = "Hamburguesa", maxLength = 60, requiredMode = Schema.RequiredMode.REQUIRED)
        String name,
        @Schema(example = "25", minimum = "0", maximum = "1000000", requiredMode = Schema.RequiredMode.REQUIRED)
        Integer stock) {
}
