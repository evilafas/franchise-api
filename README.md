# Franchise API

API reactiva para gestionar **franquicias**, sus **sucursales** y los **productos** de cada sucursal.

[![CI](https://github.com/evilafas/franchise-api/actions/workflows/ci.yml/badge.svg?branch=develop)](https://github.com/evilafas/franchise-api/actions/workflows/ci.yml)
[![Quality Gate](https://sonarcloud.io/api/project_badges/measure?project=evilafas_franchise-api&metric=alert_status)](https://sonarcloud.io/summary/new_code?id=evilafas_franchise-api)
[![Coverage](https://sonarcloud.io/api/project_badges/measure?project=evilafas_franchise-api&metric=coverage)](https://sonarcloud.io/summary/new_code?id=evilafas_franchise-api)

- **API en la nube:** https://franchise-api.salmonmeadow-a476f376.eastus2.azurecontainerapps.io
- **Swagger UI:** https://franchise-api.salmonmeadow-a476f376.eastus2.azurecontainerapps.io/swagger-ui.html
- **Stack:** Java 21 · Spring Boot 4 · WebFlux · MongoDB · Docker · Terraform · Azure Container Apps · MongoDB Atlas

> La API escala a cero sin tráfico: la primera petición tras un rato puede tardar unos segundos.

## Cómo lo construí

Decidí cumplir **todos** los criterios y todos los extras. Trabajé por fases, de adentro hacia afuera: primero las reglas del negocio y al final los detalles técnicos (base de datos, HTTP, nube). Cada fase fue una rama con su Pull Request, revisada por la CI y SonarCloud antes del merge.

| Criterio | Solución |
|---|---|
| 1. Spring Boot | Spring Boot 4 + Java 21 |
| 2 a 6. Franquicias, sucursales, productos y stock | 9 endpoints REST reactivos |
| 7. Producto con más stock por sucursal | Una agregación en MongoDB |
| 8. Persistencia en la nube | MongoDB Atlas (M0 alojado en Azure) |
| ➕ Docker | Dockerfile multi-stage + docker-compose |
| ➕ Programación reactiva | WebFlux, Router Functions y Reactor de punta a punta |
| ➕ Renombrar franquicia, sucursal y producto | `PATCH` sobre cada recurso |
| ➕ Infraestructura como código | Terraform para Atlas y Azure |
| ➕ Despliegue en la nube | Azure Container Apps + imagen en GHCR |

## Arquitectura

Usé **Clean Architecture con el [scaffold de Bancolombia](https://github.com/bancolombia/scaffold-clean-architecture)**. Lo elegí porque separa el negocio de la tecnología y porque cada capa es un módulo Gradle: la tarea `validateStructure`, que corre en la CI, falla si alguien rompe la dirección de las dependencias.

```mermaid
flowchart TB
    WEB["<b>reactive-web</b><br/>Rutas · Handlers · DTOs · Errores"]
    UC["<b>usecase</b><br/>9 casos de uso"]
    MODEL["<b>model</b><br/>Entidades · Reglas · Gateways"]
    MONGO["<b>mongo-repository</b><br/>Documentos · Agregación · Índices"]
    DB[("MongoDB")]

    WEB --> UC --> MODEL
    MONGO -. implementa .-> MODEL
    MONGO --> DB
```

Todas las dependencias apuntan al dominio. El dominio define interfaces (*gateways*) y el adaptador de MongoDB las implementa, así que el negocio nunca importa nada de Spring ni de MongoDB. Cambiar de base de datos solo implica escribir otro adaptador.

**¿Por qué reactivo?** Con WebFlux y el driver reactivo de MongoDB ningún hilo se bloquea esperando la red, así que pocos hilos atienden muchas peticiones. Todo el flujo devuelve `Mono` o `Flux`:

```mermaid
sequenceDiagram
    actor C as Cliente
    participant H as Handler
    participant U as Caso de uso
    participant R as Repositorio
    participant M as MongoDB
    C->>H: POST .../products
    H->>U: agregar producto
    U->>R: ¿existe la sucursal?
    R->>M: consulta
    Note over U: el dominio valida nombre y stock
    U->>R: guardar
    R->>M: insert
    H-->>C: 201 Created + Location
```

## Datos

Elegí **MongoDB** porque el dominio es jerárquico, tiene driver reactivo oficial y Atlas ofrece un cluster gratuito que Terraform puede crear.

Descarté guardar cada franquicia como un único documento anidado: cambiar un stock obligaría a reescribir toda la franquicia, y un documento tiene límite de 16 MB. Usé **tres colecciones con referencias**:

```mermaid
erDiagram
    FRANCHISES ||--o{ BRANCHES : tiene
    BRANCHES ||--o{ PRODUCTS : ofrece
    FRANCHISES {
        string _id
        string name
    }
    BRANCHES {
        string _id
        string franchiseId
        string name
    }
    PRODUCTS {
        string _id
        string franchiseId
        string branchId
        string name
        int stock
    }
```

- **Nombres únicos dentro de su padre, sin distinguir mayúsculas.** Lo garantizan índices únicos en la base, así que resiste peticiones simultáneas. Un duplicado responde `409`.
- **IDs UUID generados en el dominio**, para no depender del `ObjectId` de MongoDB.
- **Actualizaciones atómicas** con `findAndModify`.
- **Criterio 7 en una sola consulta.** La agregación filtra por franquicia, ordena por stock, toma el primer producto de cada sucursal y le agrega el nombre de la sucursal. Si hay empate, gana el nombre alfabéticamente menor. Las sucursales sin productos se omiten.

## API

| Método | Ruta | Respuesta |
|---|---|---|
| `POST` | `/api/franchises` | `201` |
| `PATCH` | `/api/franchises/{franchiseId}` | `200` |
| `GET` | `/api/franchises/{franchiseId}/top-stock-products` | `200` |
| `POST` | `/api/franchises/{franchiseId}/branches` | `201` |
| `PATCH` | `/api/franchises/{franchiseId}/branches/{branchId}` | `200` |
| `POST` | `.../branches/{branchId}/products` | `201` |
| `DELETE` | `.../branches/{branchId}/products/{productId}` | `204` |
| `PATCH` | `.../products/{productId}/stock` | `200` |
| `PATCH` | `.../products/{productId}` | `200` |

- **Rutas anidadas:** un producto solo existe dentro de su sucursal y su franquicia, y la API lo verifica.
- **`PATCH` para cambios parciales.** El stock se fija como valor absoluto, así que repetir la misma petición da el mismo resultado.
- **Validaciones en el dominio, una sola vez:** nombre de 1 a 60 caracteres; stock entero entre 0 y 1.000.000.
- **Errores con [Problem Details (RFC 9457)](https://www.rfc-editor.org/rfc/rfc9457)**, con un campo `code` para el cliente:

```json
{ "status": 409, "title": "Conflict", "detail": "Ya existe una franquicia con ese nombre",
  "instance": "/api/franchises", "code": "FRANCHISE_NAME_DUPLICATED" }
```

## Calidad

- **124 pruebas:** dominio (35), casos de uso (27), adaptador de MongoDB (32) y API HTTP (22).
- El adaptador se prueba contra un **MongoDB real con Testcontainers**, así que los índices y la agregación se verifican de verdad.
- **Cobertura ~99 %** con JaCoCo. **SonarCloud** analiza cada Pull Request.

## Nube

```mermaid
flowchart LR
    GH["GitHub"] --> CI["Actions:<br/>CI + Sonar"]
    GH --> PUB["Actions:<br/>publicar imagen"] --> GHCR[("GHCR")]
    TF["Terraform"] -. crea .-> CA
    TF -. crea .-> DB
    GHCR --> CA["Azure Container Apps<br/>HTTPS · escala 0-1"]
    U["Cliente"] --> CA
    CA -- TLS --> DB[("MongoDB Atlas M0<br/>Azure eastus2")]
```

- **Azure Container Apps:** sin servidores que administrar, con HTTPS incluido y escala a cero, así que no cuesta sin tráfico.
- **Terraform** crea los 9 recursos de Azure y Atlas, incluido un usuario de base de datos con mínimo privilegio y contraseña aleatoria. La cadena de conexión se guarda como **secreto** de la Container App.
- **Docker multi-stage:** se compila con JDK y se ejecuta solo con JRE, con un usuario sin privilegios.
- El estado de Terraform y las credenciales **nunca se suben** al repositorio.

> El cluster gratuito de Atlas no admite red privada y Container Apps no tiene IP de salida fija, así que Atlas acepta cualquier IP. El acceso queda protegido por usuario, contraseña larga y TLS. En producción usaría un *private endpoint*.

## Git

- **`main`** guarda las versiones estables, **`develop`** la integración y **`feature/*`** una rama por fase, cada una con su PR.
- Uso **Conventional Commits** y merge commits para conservar el historial de cada fase.

## Ejecutar en local

Con **Docker** (no necesitas Java ni MongoDB):

```bash
git clone https://github.com/evilafas/franchise-api.git
cd franchise-api
docker compose up --build
```

La API queda en http://localhost:8080 y Swagger UI en http://localhost:8080/swagger-ui.html.

Pruebas (requieren Java 21 y Docker): `./gradlew build`

## Desplegar con Terraform

Requisitos: Terraform, Azure CLI y una API key de MongoDB Atlas con el permiso *Organization Project Creator*.

```powershell
az login
az provider register --namespace Microsoft.App
az provider register --namespace Microsoft.OperationalInsights
$env:ARM_SUBSCRIPTION_ID = az account show --query id -o tsv
$env:MONGODB_ATLAS_PUBLIC_KEY = Read-Host "Public key"
$env:MONGODB_ATLAS_PRIVATE_KEY = Read-Host "Private key" -MaskInput

cd infra/terraform
copy terraform.tfvars.example terraform.tfvars   # escribe tu atlas_org_id
terraform init
terraform apply
```

Tarda unos 5 a 10 minutos y al final muestra `api_url` y `swagger_url`. Para borrarlo todo: `terraform destroy`.

## Probar la API

Lo más fácil es **Swagger UI**: elige un endpoint, pulsa *Try it out* y luego *Execute*.

Desde la terminal, este recorrido cubre todos los criterios. Reemplaza cada `<id>` con el valor que devuelve la respuesta anterior:

```bash
API=https://franchise-api.salmonmeadow-a476f376.eastus2.azurecontainerapps.io   # o http://localhost:8080
J="Content-Type: application/json"

# Crear franquicia, sucursal y productos
curl -X POST $API/api/franchises -H "$J" -d '{"name":"Burger Co"}'
F=<id>
curl -X POST $API/api/franchises/$F/branches -H "$J" -d '{"name":"Centro"}'
B=<id>
curl -X POST $API/api/franchises/$F/branches/$B/products -H "$J" -d '{"name":"Hamburguesa","stock":40}'
P=<id>
curl -X POST $API/api/franchises/$F/branches/$B/products -H "$J" -d '{"name":"Papas","stock":25}'

# Producto con más stock por sucursal -> Hamburguesa (40)
curl $API/api/franchises/$F/top-stock-products

# Cambiar stock y volver a consultar -> ahora gana Papas (25)
curl -X PATCH $API/api/franchises/$F/branches/$B/products/$P/stock -H "$J" -d '{"stock":5}'
curl $API/api/franchises/$F/top-stock-products

# Renombrar
curl -X PATCH $API/api/franchises/$F -H "$J" -d '{"name":"Burger Company"}'
curl -X PATCH $API/api/franchises/$F/branches/$B -H "$J" -d '{"name":"Centro Norte"}'
curl -X PATCH $API/api/franchises/$F/branches/$B/products/$P -H "$J" -d '{"name":"Hamburguesa doble"}'

# Eliminar producto -> 204
curl -i -X DELETE $API/api/franchises/$F/branches/$B/products/$P

# Errores: 409 duplicado, 400 stock inválido, 404 inexistente
curl -X POST $API/api/franchises -H "$J" -d '{"name":"burger company"}'
curl -X POST $API/api/franchises/$F/branches/$B/products -H "$J" -d '{"name":"Agua","stock":-1}'
curl $API/api/franchises/no-existe/top-stock-products
```

### Pruebas de aceptación con Karate

En [`e2e/karate/franchise.feature`](e2e/karate/franchise.feature) hay escenarios en [Karate](https://github.com/karatelabs/karate) que prueban la API desplegada desde afuera, como lo haría un cliente:

```gherkin
Scenario: Flujo básico: franquicia, sucursal, producto y consulta
  Given request { name: '#(nombre)' }
  When method post
  Then status 201
  * def franchiseId = response.id

  Given path franchiseId, 'branches'
  And request { name: 'Centro' }
  When method post
  Then status 201
  * def branchId = response.id

  Given path franchiseId, 'branches', branchId, 'products'
  And request { name: 'Hamburguesa', stock: 40 }
  When method post
  Then status 201

  Given path franchiseId, 'top-stock-products'
  When method get
  Then status 200
  And match response == [{ branchId: '#(branchId)', branchName: 'Centro', productId: '#uuid', productName: 'Hamburguesa', stock: 40 }]
```

Además del flujo básico, los escenarios cubren el cambio de stock y la eliminación de un producto, el 409 por nombre duplicado, el 400 por stock inválido y el 404 por franquicia inexistente. Para ejecutarlos, descarga `karate-<versión>.jar` desde las [releases de Karate](https://github.com/karatelabs/karate/releases) y corre:

```bash
java -jar karate.jar e2e/karate                       # contra http://localhost:8080
java -Dapi=<url de la API> -jar karate.jar e2e/karate  # contra la nube
```

El reporte HTML queda en `target/karate-reports/`.
