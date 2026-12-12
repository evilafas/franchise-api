package co.com.franchise.api.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Información general de la documentación OpenAPI, disponible en /swagger-ui.html.
 */
@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI franchiseOpenApi() {
        return new OpenAPI().info(new Info()
                .title("Franchise API")
                .version("1.0.0")
                .description("API reactiva para gestionar franquicias, sus sucursales y los productos "
                        + "ofertados en cada sucursal. Los errores siguen el formato Problem Details "
                        + "(RFC 9457) con un campo adicional 'code'."));
    }
}
