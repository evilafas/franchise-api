package co.com.franchise.api.handler;

import co.com.franchise.api.dto.BranchResponse;
import co.com.franchise.api.dto.NameRequest;
import co.com.franchise.usecase.addbranch.AddBranchUseCase;
import co.com.franchise.usecase.updatebranchname.UpdateBranchNameUseCase;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.server.ServerRequest;
import org.springframework.web.reactive.function.server.ServerResponse;
import reactor.core.publisher.Mono;

import java.net.URI;

@Component
@RequiredArgsConstructor
public class BranchHandler {

    private final AddBranchUseCase addBranchUseCase;
    private final UpdateBranchNameUseCase updateBranchNameUseCase;

    /** Criterio 3. */
    public Mono<ServerResponse> add(ServerRequest request) {
        String franchiseId = request.pathVariable("franchiseId");
        return RequestBodies.required(request, NameRequest.class)
                .flatMap(body -> addBranchUseCase.execute(franchiseId, body.name()))
                .map(BranchResponse::from)
                .flatMap(branch -> ServerResponse
                        .created(URI.create("/api/franchises/" + franchiseId + "/branches/" + branch.id()))
                        .bodyValue(branch));
    }

    /** Plus: renombrar sucursal. */
    public Mono<ServerResponse> updateName(ServerRequest request) {
        String franchiseId = request.pathVariable("franchiseId");
        String branchId = request.pathVariable("branchId");
        return RequestBodies.required(request, NameRequest.class)
                .flatMap(body -> updateBranchNameUseCase.execute(franchiseId, branchId, body.name()))
                .map(BranchResponse::from)
                .flatMap(branch -> ServerResponse.ok().bodyValue(branch));
    }
}
