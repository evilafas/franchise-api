package co.com.franchise.api;

import co.com.franchise.api.dto.BranchResponse;
import co.com.franchise.api.dto.FranchiseResponse;
import co.com.franchise.api.dto.NameRequest;
import co.com.franchise.api.dto.ProductRequest;
import co.com.franchise.api.dto.ProductResponse;
import co.com.franchise.api.dto.StockRequest;
import co.com.franchise.api.dto.TopStockProductResponse;
import co.com.franchise.api.error.ErrorResponses;
import co.com.franchise.api.handler.BranchHandler;
import co.com.franchise.api.handler.FranchiseHandler;
import co.com.franchise.api.handler.ProductHandler;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.parameters.RequestBody;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import org.springdoc.core.annotations.RouterOperation;
import org.springdoc.core.annotations.RouterOperations;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.reactive.function.server.RouterFunction;
import org.springframework.web.reactive.function.server.ServerResponse;

import static org.springframework.web.reactive.function.server.RequestPredicates.DELETE;
import static org.springframework.web.reactive.function.server.RequestPredicates.GET;
import static org.springframework.web.reactive.function.server.RequestPredicates.PATCH;
import static org.springframework.web.reactive.function.server.RequestPredicates.POST;
import static org.springframework.web.reactive.function.server.RouterFunctions.route;

/**
 * Rutas de la API. Las anotaciones solo alimentan la documentación OpenAPI (Swagger UI).
 */
@Configuration
public class RouterRest {

    static final String FRANCHISES = "/api/franchises";
    static final String FRANCHISE = FRANCHISES + "/{franchiseId}";
    static final String BRANCHES = FRANCHISE + "/branches";
    static final String BRANCH = BRANCHES + "/{branchId}";
    static final String PRODUCTS = BRANCH + "/products";
    static final String PRODUCT = PRODUCTS + "/{productId}";

    @Bean
    @RouterOperations({
            @RouterOperation(path = FRANCHISES, method = RequestMethod.POST,
                    beanClass = FranchiseHandler.class, beanMethod = "create",
                    operation = @Operation(operationId = "createFranchise", tags = "Franquicias",
                            summary = "Crear una franquicia",
                            requestBody = @RequestBody(required = true,
                                    content = @Content(schema = @Schema(implementation = NameRequest.class))),
                            responses = {
                                    @ApiResponse(responseCode = "201", description = "Franquicia creada",
                                            content = @Content(schema = @Schema(implementation = FranchiseResponse.class))),
                                    @ApiResponse(responseCode = "400", description = "Nombre inválido", content = @Content(schema = @Schema(implementation = ProblemDetail.class))),
                                    @ApiResponse(responseCode = "409", description = "Nombre duplicado", content = @Content(schema = @Schema(implementation = ProblemDetail.class)))})),
            @RouterOperation(path = FRANCHISE, method = RequestMethod.PATCH,
                    beanClass = FranchiseHandler.class, beanMethod = "updateName",
                    operation = @Operation(operationId = "updateFranchiseName", tags = "Franquicias",
                            summary = "Actualizar el nombre de una franquicia",
                            parameters = @Parameter(in = ParameterIn.PATH, name = "franchiseId", required = true),
                            requestBody = @RequestBody(required = true,
                                    content = @Content(schema = @Schema(implementation = NameRequest.class))),
                            responses = {
                                    @ApiResponse(responseCode = "200", description = "Franquicia actualizada",
                                            content = @Content(schema = @Schema(implementation = FranchiseResponse.class))),
                                    @ApiResponse(responseCode = "400", description = "Nombre inválido", content = @Content(schema = @Schema(implementation = ProblemDetail.class))),
                                    @ApiResponse(responseCode = "404", description = "La franquicia no existe", content = @Content(schema = @Schema(implementation = ProblemDetail.class))),
                                    @ApiResponse(responseCode = "409", description = "Nombre duplicado", content = @Content(schema = @Schema(implementation = ProblemDetail.class)))})),
            @RouterOperation(path = FRANCHISE + "/top-stock-products", method = RequestMethod.GET,
                    beanClass = FranchiseHandler.class, beanMethod = "topStockProducts",
                    operation = @Operation(operationId = "getTopStockProducts", tags = "Franquicias",
                            summary = "Producto con más stock de cada sucursal de la franquicia",
                            description = "Una entrada por sucursal con productos. En empate de stock gana el "
                                    + "nombre alfabéticamente menor. Ordenado por nombre de sucursal.",
                            parameters = @Parameter(in = ParameterIn.PATH, name = "franchiseId", required = true),
                            responses = {
                                    @ApiResponse(responseCode = "200", description = "Listado de productos con su sucursal",
                                            content = @Content(array = @ArraySchema(schema = @Schema(implementation = TopStockProductResponse.class)))),
                                    @ApiResponse(responseCode = "404", description = "La franquicia no existe", content = @Content(schema = @Schema(implementation = ProblemDetail.class)))})),
            @RouterOperation(path = BRANCHES, method = RequestMethod.POST,
                    beanClass = BranchHandler.class, beanMethod = "add",
                    operation = @Operation(operationId = "addBranch", tags = "Sucursales",
                            summary = "Agregar una sucursal a una franquicia",
                            parameters = @Parameter(in = ParameterIn.PATH, name = "franchiseId", required = true),
                            requestBody = @RequestBody(required = true,
                                    content = @Content(schema = @Schema(implementation = NameRequest.class))),
                            responses = {
                                    @ApiResponse(responseCode = "201", description = "Sucursal creada",
                                            content = @Content(schema = @Schema(implementation = BranchResponse.class))),
                                    @ApiResponse(responseCode = "400", description = "Nombre inválido", content = @Content(schema = @Schema(implementation = ProblemDetail.class))),
                                    @ApiResponse(responseCode = "404", description = "La franquicia no existe", content = @Content(schema = @Schema(implementation = ProblemDetail.class))),
                                    @ApiResponse(responseCode = "409", description = "Nombre duplicado en la franquicia", content = @Content(schema = @Schema(implementation = ProblemDetail.class)))})),
            @RouterOperation(path = BRANCH, method = RequestMethod.PATCH,
                    beanClass = BranchHandler.class, beanMethod = "updateName",
                    operation = @Operation(operationId = "updateBranchName", tags = "Sucursales",
                            summary = "Actualizar el nombre de una sucursal",
                            parameters = {
                                    @Parameter(in = ParameterIn.PATH, name = "franchiseId", required = true),
                                    @Parameter(in = ParameterIn.PATH, name = "branchId", required = true)},
                            requestBody = @RequestBody(required = true,
                                    content = @Content(schema = @Schema(implementation = NameRequest.class))),
                            responses = {
                                    @ApiResponse(responseCode = "200", description = "Sucursal actualizada",
                                            content = @Content(schema = @Schema(implementation = BranchResponse.class))),
                                    @ApiResponse(responseCode = "400", description = "Nombre inválido", content = @Content(schema = @Schema(implementation = ProblemDetail.class))),
                                    @ApiResponse(responseCode = "404", description = "La sucursal no existe en la franquicia", content = @Content(schema = @Schema(implementation = ProblemDetail.class))),
                                    @ApiResponse(responseCode = "409", description = "Nombre duplicado en la franquicia", content = @Content(schema = @Schema(implementation = ProblemDetail.class)))})),
            @RouterOperation(path = PRODUCTS, method = RequestMethod.POST,
                    beanClass = ProductHandler.class, beanMethod = "add",
                    operation = @Operation(operationId = "addProduct", tags = "Productos",
                            summary = "Agregar un producto a una sucursal",
                            parameters = {
                                    @Parameter(in = ParameterIn.PATH, name = "franchiseId", required = true),
                                    @Parameter(in = ParameterIn.PATH, name = "branchId", required = true)},
                            requestBody = @RequestBody(required = true,
                                    content = @Content(schema = @Schema(implementation = ProductRequest.class))),
                            responses = {
                                    @ApiResponse(responseCode = "201", description = "Producto creado",
                                            content = @Content(schema = @Schema(implementation = ProductResponse.class))),
                                    @ApiResponse(responseCode = "400", description = "Nombre o stock inválido", content = @Content(schema = @Schema(implementation = ProblemDetail.class))),
                                    @ApiResponse(responseCode = "404", description = "La sucursal no existe en la franquicia", content = @Content(schema = @Schema(implementation = ProblemDetail.class))),
                                    @ApiResponse(responseCode = "409", description = "Nombre duplicado en la sucursal", content = @Content(schema = @Schema(implementation = ProblemDetail.class)))})),
            @RouterOperation(path = PRODUCT, method = RequestMethod.DELETE,
                    beanClass = ProductHandler.class, beanMethod = "delete",
                    operation = @Operation(operationId = "deleteProduct", tags = "Productos",
                            summary = "Eliminar un producto de una sucursal",
                            parameters = {
                                    @Parameter(in = ParameterIn.PATH, name = "franchiseId", required = true),
                                    @Parameter(in = ParameterIn.PATH, name = "branchId", required = true),
                                    @Parameter(in = ParameterIn.PATH, name = "productId", required = true)},
                            responses = {
                                    @ApiResponse(responseCode = "204", description = "Producto eliminado"),
                                    @ApiResponse(responseCode = "404", description = "El producto no existe en la sucursal", content = @Content(schema = @Schema(implementation = ProblemDetail.class)))})),
            @RouterOperation(path = PRODUCT + "/stock", method = RequestMethod.PATCH,
                    beanClass = ProductHandler.class, beanMethod = "updateStock",
                    operation = @Operation(operationId = "updateProductStock", tags = "Productos",
                            summary = "Modificar el stock de un producto",
                            parameters = {
                                    @Parameter(in = ParameterIn.PATH, name = "franchiseId", required = true),
                                    @Parameter(in = ParameterIn.PATH, name = "branchId", required = true),
                                    @Parameter(in = ParameterIn.PATH, name = "productId", required = true)},
                            requestBody = @RequestBody(required = true,
                                    content = @Content(schema = @Schema(implementation = StockRequest.class))),
                            responses = {
                                    @ApiResponse(responseCode = "200", description = "Stock actualizado",
                                            content = @Content(schema = @Schema(implementation = ProductResponse.class))),
                                    @ApiResponse(responseCode = "400", description = "Stock inválido", content = @Content(schema = @Schema(implementation = ProblemDetail.class))),
                                    @ApiResponse(responseCode = "404", description = "El producto no existe en la sucursal", content = @Content(schema = @Schema(implementation = ProblemDetail.class)))})),
            @RouterOperation(path = PRODUCT, method = RequestMethod.PATCH,
                    beanClass = ProductHandler.class, beanMethod = "updateName",
                    operation = @Operation(operationId = "updateProductName", tags = "Productos",
                            summary = "Actualizar el nombre de un producto",
                            parameters = {
                                    @Parameter(in = ParameterIn.PATH, name = "franchiseId", required = true),
                                    @Parameter(in = ParameterIn.PATH, name = "branchId", required = true),
                                    @Parameter(in = ParameterIn.PATH, name = "productId", required = true)},
                            requestBody = @RequestBody(required = true,
                                    content = @Content(schema = @Schema(implementation = NameRequest.class))),
                            responses = {
                                    @ApiResponse(responseCode = "200", description = "Producto actualizado",
                                            content = @Content(schema = @Schema(implementation = ProductResponse.class))),
                                    @ApiResponse(responseCode = "400", description = "Nombre inválido", content = @Content(schema = @Schema(implementation = ProblemDetail.class))),
                                    @ApiResponse(responseCode = "404", description = "El producto no existe en la sucursal", content = @Content(schema = @Schema(implementation = ProblemDetail.class))),
                                    @ApiResponse(responseCode = "409", description = "Nombre duplicado en la sucursal", content = @Content(schema = @Schema(implementation = ProblemDetail.class)))}))
    })
    public RouterFunction<ServerResponse> apiRoutes(FranchiseHandler franchiseHandler,
                                                    BranchHandler branchHandler,
                                                    ProductHandler productHandler,
                                                    ErrorResponses errorResponses) {
        return route(POST(FRANCHISES), franchiseHandler::create)
                .andRoute(PATCH(FRANCHISE), franchiseHandler::updateName)
                .andRoute(GET(FRANCHISE + "/top-stock-products"), franchiseHandler::topStockProducts)
                .andRoute(POST(BRANCHES), branchHandler::add)
                .andRoute(PATCH(BRANCH), branchHandler::updateName)
                .andRoute(POST(PRODUCTS), productHandler::add)
                .andRoute(DELETE(PRODUCT), productHandler::delete)
                .andRoute(PATCH(PRODUCT + "/stock"), productHandler::updateStock)
                .andRoute(PATCH(PRODUCT), productHandler::updateName)
                .filter(errorResponses.filter());
    }
}
