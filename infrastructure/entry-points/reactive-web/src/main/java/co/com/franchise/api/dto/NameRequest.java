package co.com.franchise.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * Cuerpo para crear franquicias o sucursales y para renombrar cualquier recurso.
 * Las reglas del nombre (obligatorio, máximo 60 caracteres) las valida el dominio.
 */
@Schema(description = "Nombre del recurso")
public record NameRequest(
        @Schema(example = "Sucursal Centro", maxLength = 60, requiredMode = Schema.RequiredMode.REQUIRED)
        String name) {
}
