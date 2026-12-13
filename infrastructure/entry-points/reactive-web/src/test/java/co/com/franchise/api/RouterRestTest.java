package co.com.franchise.api;

import co.com.franchise.api.error.ErrorResponses;
import co.com.franchise.api.handler.BranchHandler;
import co.com.franchise.api.handler.FranchiseHandler;
import co.com.franchise.api.handler.ProductHandler;
import co.com.franchise.model.branch.Branch;
import co.com.franchise.model.exception.BusinessErrorMessage;
import co.com.franchise.model.exception.BusinessException;
import co.com.franchise.model.franchise.Franchise;
import co.com.franchise.model.product.Product;
import co.com.franchise.model.product.TopStockProduct;
import co.com.franchise.usecase.addbranch.AddBranchUseCase;
import co.com.franchise.usecase.addproduct.AddProductUseCase;
import co.com.franchise.usecase.createfranchise.CreateFranchiseUseCase;
import co.com.franchise.usecase.deleteproduct.DeleteProductUseCase;
import co.com.franchise.usecase.gettopstockproducts.GetTopStockProductsUseCase;
import co.com.franchise.usecase.updatebranchname.UpdateBranchNameUseCase;
import co.com.franchise.usecase.updatefranchisename.UpdateFranchiseNameUseCase;
import co.com.franchise.usecase.updateproductname.UpdateProductNameUseCase;
import co.com.franchise.usecase.updateproductstock.UpdateProductStockUseCase;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.reactive.server.WebTestClient;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * Pruebas de la capa HTTP: rutas, códigos de estado, cuerpos y formato de errores.
 * Los casos de uso se simulan; su lógica tiene sus propias pruebas.
 */
class RouterRestTest {

    private static final String F = "/api/franchises/f1";
    private static final String B = F + "/branches/b1";
    private static final String P = B + "/products/p1";

    private final Franchise franchise = Franchise.builder().id("f1").name("Franquicia").build();
    private final Branch branch = Branch.builder().id("b1").franchiseId("f1").name("Centro").build();
    private final Product product = Product.builder()
            .id("p1").franchiseId("f1").branchId("b1").name("Hamburguesa").stock(10).build();

    private final CreateFranchiseUseCase createFranchise = mock(CreateFranchiseUseCase.class);
    private final UpdateFranchiseNameUseCase updateFranchiseName = mock(UpdateFranchiseNameUseCase.class);
    private final GetTopStockProductsUseCase getTopStock = mock(GetTopStockProductsUseCase.class);
    private final AddBranchUseCase addBranch = mock(AddBranchUseCase.class);
    private final UpdateBranchNameUseCase updateBranchName = mock(UpdateBranchNameUseCase.class);
    private final AddProductUseCase addProduct = mock(AddProductUseCase.class);
    private final DeleteProductUseCase deleteProduct = mock(DeleteProductUseCase.class);
    private final UpdateProductStockUseCase updateStock = mock(UpdateProductStockUseCase.class);
    private final UpdateProductNameUseCase updateProductName = mock(UpdateProductNameUseCase.class);

    private WebTestClient client;

    @BeforeEach
    void setUp() {
        RouterRest router = new RouterRest();
        client = WebTestClient.bindToRouterFunction(router.apiRoutes(
                        new FranchiseHandler(createFranchise, updateFranchiseName, getTopStock),
                        new BranchHandler(addBranch, updateBranchName),
                        new ProductHandler(addProduct, deleteProduct, updateStock, updateProductName),
                        new ErrorResponses()))
                .build();
    }

    // ---------- Franquicias ----------

    @Test
    void creaFranquiciaCon201YLocation() {
        when(createFranchise.execute("Franquicia")).thenReturn(Mono.just(franchise));

        post("/api/franchises", "{\"name\":\"Franquicia\"}")
                .expectStatus().isCreated()
                .expectHeader().location("/api/franchises/f1")
                .expectBody()
                .jsonPath("$.id").isEqualTo("f1")
                .jsonPath("$.name").isEqualTo("Franquicia");
    }

    @Test
    void crearSinCuerpoDevuelve400() {
        client.post().uri("/api/franchises").contentType(MediaType.APPLICATION_JSON).exchange()
                .expectStatus().isBadRequest()
                .expectHeader().contentType(MediaType.APPLICATION_PROBLEM_JSON)
                .expectBody()
                .jsonPath("$.code").isEqualTo("INVALID_REQUEST")
                .jsonPath("$.detail").isEqualTo("El cuerpo de la petición es obligatorio");
    }

    @Test
    void jsonMalFormadoDevuelve400() {
        post("/api/franchises", "{\"name\":")
                .expectStatus().isBadRequest()
                .expectBody()
                .jsonPath("$.code").isEqualTo("INVALID_REQUEST");
    }

    @Test
    void errorDeValidacionDevuelveProblemDetails400() {
        when(createFranchise.execute(any())).thenReturn(
                Mono.error(new BusinessException(BusinessErrorMessage.INVALID_NAME)));

        post("/api/franchises", "{\"name\":\"\"}")
                .expectStatus().isBadRequest()
                .expectHeader().contentType(MediaType.APPLICATION_PROBLEM_JSON)
                .expectBody()
                .jsonPath("$.status").isEqualTo(400)
                .jsonPath("$.title").isEqualTo("Bad Request")
                .jsonPath("$.code").isEqualTo("INVALID_NAME")
                .jsonPath("$.detail").isEqualTo(BusinessErrorMessage.INVALID_NAME.getMessage())
                .jsonPath("$.instance").isEqualTo("/api/franchises");
    }

    @Test
    void nombreDuplicadoDevuelve409() {
        when(createFranchise.execute("Franquicia")).thenReturn(
                Mono.error(new BusinessException(BusinessErrorMessage.FRANCHISE_NAME_DUPLICATED)));

        post("/api/franchises", "{\"name\":\"Franquicia\"}")
                .expectStatus().isEqualTo(409)
                .expectBody().jsonPath("$.code").isEqualTo("FRANCHISE_NAME_DUPLICATED");
    }

    @Test
    void renombraFranquicia() {
        when(updateFranchiseName.execute("f1", "Nueva")).thenReturn(Mono.just(franchise.rename("Nueva")));

        patch(F, "{\"name\":\"Nueva\"}")
                .expectStatus().isOk()
                .expectBody().jsonPath("$.name").isEqualTo("Nueva");
    }

    @Test
    void renombrarFranquiciaInexistenteDevuelve404() {
        when(updateFranchiseName.execute("f1", "Nueva")).thenReturn(
                Mono.error(new BusinessException(BusinessErrorMessage.FRANCHISE_NOT_FOUND)));

        patch(F, "{\"name\":\"Nueva\"}")
                .expectStatus().isNotFound()
                .expectBody()
                .jsonPath("$.code").isEqualTo("FRANCHISE_NOT_FOUND")
                .jsonPath("$.instance").isEqualTo(F);
    }

    @Test
    void devuelveProductoConMasStockPorSucursal() {
        when(getTopStock.execute("f1")).thenReturn(Flux.just(
                TopStockProduct.builder().branchId("b1").branchName("Centro")
                        .productId("p1").productName("Hamburguesa").stock(40).build(),
                TopStockProduct.builder().branchId("b2").branchName("Norte")
                        .productId("p2").productName("Helado").stock(85).build()));

        client.get().uri(F + "/top-stock-products").exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.length()").isEqualTo(2)
                .jsonPath("$[0].branchName").isEqualTo("Centro")
                .jsonPath("$[0].productName").isEqualTo("Hamburguesa")
                .jsonPath("$[1].branchId").isEqualTo("b2")
                .jsonPath("$[1].stock").isEqualTo(85);
    }

    @Test
    void topStockDeFranquiciaSinProductosDevuelveListaVacia() {
        when(getTopStock.execute("f1")).thenReturn(Flux.empty());

        client.get().uri(F + "/top-stock-products").exchange()
                .expectStatus().isOk()
                .expectBody().json("[]");
    }

    @Test
    void topStockDeFranquiciaInexistenteDevuelve404() {
        when(getTopStock.execute("f1")).thenReturn(
                Flux.error(new BusinessException(BusinessErrorMessage.FRANCHISE_NOT_FOUND)));

        client.get().uri(F + "/top-stock-products").exchange()
                .expectStatus().isNotFound()
                .expectBody().jsonPath("$.code").isEqualTo("FRANCHISE_NOT_FOUND");
    }

    // ---------- Sucursales ----------

    @Test
    void agregaSucursalCon201YLocation() {
        when(addBranch.execute("f1", "Centro")).thenReturn(Mono.just(branch));

        post(F + "/branches", "{\"name\":\"Centro\"}")
                .expectStatus().isCreated()
                .expectHeader().location(B)
                .expectBody()
                .jsonPath("$.franchiseId").isEqualTo("f1")
                .jsonPath("$.name").isEqualTo("Centro");
    }

    @Test
    void renombraSucursal() {
        when(updateBranchName.execute("f1", "b1", "Norte")).thenReturn(Mono.just(branch.rename("Norte")));

        patch(B, "{\"name\":\"Norte\"}")
                .expectStatus().isOk()
                .expectBody().jsonPath("$.name").isEqualTo("Norte");
    }

    // ---------- Productos ----------

    @Test
    void agregaProductoCon201YLocation() {
        when(addProduct.execute("f1", "b1", "Hamburguesa", 10)).thenReturn(Mono.just(product));

        post(B + "/products", "{\"name\":\"Hamburguesa\",\"stock\":10}")
                .expectStatus().isCreated()
                .expectHeader().location(P)
                .expectBody()
                .jsonPath("$.branchId").isEqualTo("b1")
                .jsonPath("$.stock").isEqualTo(10);
    }

    @Test
    void eliminaProductoCon204() {
        when(deleteProduct.execute("f1", "b1", "p1")).thenReturn(Mono.empty());

        client.delete().uri(P).exchange()
                .expectStatus().isNoContent()
                .expectBody().isEmpty();
    }

    @Test
    void eliminarProductoInexistenteDevuelve404() {
        when(deleteProduct.execute("f1", "b1", "p1")).thenReturn(
                Mono.error(new BusinessException(BusinessErrorMessage.PRODUCT_NOT_FOUND)));

        client.delete().uri(P).exchange()
                .expectStatus().isNotFound()
                .expectBody().jsonPath("$.code").isEqualTo("PRODUCT_NOT_FOUND");
    }

    @Test
    void modificaElStock() {
        when(updateStock.execute("f1", "b1", "p1", 99)).thenReturn(Mono.just(product.withStock(99)));

        patch(P + "/stock", "{\"stock\":99}")
                .expectStatus().isOk()
                .expectBody().jsonPath("$.stock").isEqualTo(99);
    }

    @Test
    void stockConTipoIncorrectoDevuelve400() {
        patch(P + "/stock", "{\"stock\":\"muchos\"}")
                .expectStatus().isBadRequest()
                .expectBody().jsonPath("$.code").isEqualTo("INVALID_REQUEST");
    }

    @Test
    void renombraProducto() {
        when(updateProductName.execute("f1", "b1", "p1", "Doble carne"))
                .thenReturn(Mono.just(product.rename("Doble carne")));

        patch(P, "{\"name\":\"Doble carne\"}")
                .expectStatus().isOk()
                .expectBody().jsonPath("$.name").isEqualTo("Doble carne");
    }

    // ---------- Errores inesperados ----------

    @Test
    void errorInesperadoDevuelve500SinDetallesInternos() {
        when(createFranchise.execute(any())).thenReturn(Mono.error(new IllegalStateException("secreto interno")));

        post("/api/franchises", "{\"name\":\"Franquicia\"}")
                .expectStatus().is5xxServerError()
                .expectBody()
                .jsonPath("$.code").isEqualTo("INTERNAL_ERROR")
                .jsonPath("$.detail").isEqualTo("Ocurrió un error inesperado");
    }

    private WebTestClient.ResponseSpec post(String uri, String json) {
        return client.post().uri(uri).contentType(MediaType.APPLICATION_JSON).bodyValue(json).exchange();
    }

    private WebTestClient.ResponseSpec patch(String uri, String json) {
        return client.patch().uri(uri).contentType(MediaType.APPLICATION_JSON).bodyValue(json).exchange();
    }
}
