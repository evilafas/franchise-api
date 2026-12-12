package co.com.franchise.api.handler;

import co.com.franchise.api.dto.FranchiseResponse;
import co.com.franchise.api.dto.NameRequest;
import co.com.franchise.api.dto.TopStockProductResponse;
import co.com.franchise.usecase.createfranchise.CreateFranchiseUseCase;
import co.com.franchise.usecase.gettopstockproducts.GetTopStockProductsUseCase;
import co.com.franchise.usecase.updatefranchisename.UpdateFranchiseNameUseCase;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.server.ServerRequest;
import org.springframework.web.reactive.function.server.ServerResponse;
import reactor.core.publisher.Mono;

import java.net.URI;

@Component
@RequiredArgsConstructor
public class FranchiseHandler {

    private final CreateFranchiseUseCase createFranchiseUseCase;
    private final UpdateFranchiseNameUseCase updateFranchiseNameUseCase;
    private final GetTopStockProductsUseCase getTopStockProductsUseCase;

    /** Criterio 2. */
    public Mono<ServerResponse> create(ServerRequest request) {
        return RequestBodies.required(request, NameRequest.class)
                .flatMap(body -> createFranchiseUseCase.execute(body.name()))
                .map(FranchiseResponse::from)
                .flatMap(franchise -> ServerResponse
                        .created(URI.create("/api/franchises/" + franchise.id()))
                        .bodyValue(franchise));
    }

    /** Plus: renombrar franquicia. */
    public Mono<ServerResponse> updateName(ServerRequest request) {
        String franchiseId = request.pathVariable("franchiseId");
        return RequestBodies.required(request, NameRequest.class)
                .flatMap(body -> updateFranchiseNameUseCase.execute(franchiseId, body.name()))
                .map(FranchiseResponse::from)
                .flatMap(franchise -> ServerResponse.ok().bodyValue(franchise));
    }

    /** Criterio 7. */
    public Mono<ServerResponse> topStockProducts(ServerRequest request) {
        String franchiseId = request.pathVariable("franchiseId");
        return getTopStockProductsUseCase.execute(franchiseId)
                .map(TopStockProductResponse::from)
                .collectList()
                .flatMap(products -> ServerResponse.ok().bodyValue(products));
    }
}
