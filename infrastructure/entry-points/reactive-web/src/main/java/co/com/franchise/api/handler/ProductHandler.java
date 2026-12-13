package co.com.franchise.api.handler;

import co.com.franchise.api.dto.NameRequest;
import co.com.franchise.api.dto.ProductRequest;
import co.com.franchise.api.dto.ProductResponse;
import co.com.franchise.api.dto.StockRequest;
import co.com.franchise.usecase.addproduct.AddProductUseCase;
import co.com.franchise.usecase.deleteproduct.DeleteProductUseCase;
import co.com.franchise.usecase.updateproductname.UpdateProductNameUseCase;
import co.com.franchise.usecase.updateproductstock.UpdateProductStockUseCase;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.server.ServerRequest;
import org.springframework.web.reactive.function.server.ServerResponse;
import reactor.core.publisher.Mono;

import java.net.URI;

@Component
@RequiredArgsConstructor
public class ProductHandler {

    private final AddProductUseCase addProductUseCase;
    private final DeleteProductUseCase deleteProductUseCase;
    private final UpdateProductStockUseCase updateProductStockUseCase;
    private final UpdateProductNameUseCase updateProductNameUseCase;

    /** Criterio 4. */
    public Mono<ServerResponse> add(ServerRequest request) {
        String franchiseId = request.pathVariable("franchiseId");
        String branchId = request.pathVariable("branchId");
        return RequestBodies.required(request, ProductRequest.class)
                .flatMap(body -> addProductUseCase.execute(franchiseId, branchId, body.name(), body.stock()))
                .map(ProductResponse::from)
                .flatMap(product -> ServerResponse
                        .created(URI.create("/api/franchises/" + franchiseId + "/branches/" + branchId
                                + "/products/" + product.id()))
                        .bodyValue(product));
    }

    /** Criterio 5. */
    public Mono<ServerResponse> delete(ServerRequest request) {
        return deleteProductUseCase.execute(
                        request.pathVariable("franchiseId"),
                        request.pathVariable("branchId"),
                        request.pathVariable("productId"))
                .then(ServerResponse.noContent().build());
    }

    /** Criterio 6. */
    public Mono<ServerResponse> updateStock(ServerRequest request) {
        return RequestBodies.required(request, StockRequest.class)
                .flatMap(body -> updateProductStockUseCase.execute(
                        request.pathVariable("franchiseId"),
                        request.pathVariable("branchId"),
                        request.pathVariable("productId"),
                        body.stock()))
                .map(ProductResponse::from)
                .flatMap(product -> ServerResponse.ok().bodyValue(product));
    }

    /** Plus: renombrar producto. */
    public Mono<ServerResponse> updateName(ServerRequest request) {
        return RequestBodies.required(request, NameRequest.class)
                .flatMap(body -> updateProductNameUseCase.execute(
                        request.pathVariable("franchiseId"),
                        request.pathVariable("branchId"),
                        request.pathVariable("productId"),
                        body.name()))
                .map(ProductResponse::from)
                .flatMap(product -> ServerResponse.ok().bodyValue(product));
    }
}
