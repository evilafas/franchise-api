package co.com.franchise.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Nuevo stock del producto (valor absoluto)")
public record StockRequest(
        @Schema(example = "50", minimum = "0", maximum = "1000000", requiredMode = Schema.RequiredMode.REQUIRED)
        Integer stock) {
}
