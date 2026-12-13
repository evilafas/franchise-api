Feature: Gestión de franquicias, sucursales y productos

  Background:
    # URL de la API: http://localhost:8080 por defecto, o -Dapi=<url> al ejecutar.
    * def api = karate.properties['api'] || 'http://localhost:8080'
    * url api + '/api/franchises'
    # Nombre único por ejecución, para poder repetir las pruebas sin conflictos.
    * def nombre = 'Karate ' + java.lang.System.currentTimeMillis()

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

  Scenario: Flujo completo hasta el producto con más stock por sucursal
    # Crear la franquicia
    Given request { name: '#(nombre)' }
    When method post
    Then status 201
    And match response == { id: '#uuid', name: '#(nombre)' }
    And match responseHeaders['Location'][0] == '/api/franchises/' + response.id
    * def franchiseId = response.id

    # Agregar una sucursal
    Given path franchiseId, 'branches'
    And request { name: 'Centro' }
    When method post
    Then status 201
    And match response.franchiseId == franchiseId
    * def branchId = response.id

    # Agregar dos productos
    Given path franchiseId, 'branches', branchId, 'products'
    And request { name: 'Hamburguesa', stock: 40 }
    When method post
    Then status 201
    And match response contains { name: 'Hamburguesa', stock: 40 }
    * def productId = response.id

    Given path franchiseId, 'branches', branchId, 'products'
    And request { name: 'Papas', stock: 25 }
    When method post
    Then status 201

    # El producto con más stock de la sucursal es Hamburguesa
    Given path franchiseId, 'top-stock-products'
    When method get
    Then status 200
    And match response == [{ branchId: '#(branchId)', branchName: 'Centro', productId: '#(productId)', productName: 'Hamburguesa', stock: 40 }]

    # Al bajar su stock, ahora gana Papas
    Given path franchiseId, 'branches', branchId, 'products', productId, 'stock'
    And request { stock: 5 }
    When method patch
    Then status 200
    And match response.stock == 5

    Given path franchiseId, 'top-stock-products'
    When method get
    Then status 200
    And match response[0] contains { productName: 'Papas', stock: 25 }

    # Eliminar el producto
    Given path franchiseId, 'branches', branchId, 'products', productId
    When method delete
    Then status 204

  Scenario: Un nombre duplicado responde 409, sin distinguir mayúsculas
    Given request { name: '#(nombre)' }
    When method post
    Then status 201

    Given request { name: '#(nombre.toUpperCase())' }
    When method post
    Then status 409
    And match response contains { status: 409, code: 'FRANCHISE_NAME_DUPLICATED' }

  Scenario: Un stock fuera de rango responde 400
    Given request { name: '#(nombre)' }
    When method post
    Then status 201
    * def franchiseId = response.id

    Given path franchiseId, 'branches'
    And request { name: 'Centro' }
    When method post
    Then status 201

    Given path franchiseId, 'branches', response.id, 'products'
    And request { name: 'Agua', stock: -1 }
    When method post
    Then status 400
    And match response.code == 'INVALID_STOCK'

  Scenario: Una franquicia inexistente responde 404
    Given path 'no-existe', 'top-stock-products'
    When method get
    Then status 404
    And match response.code == 'FRANCHISE_NOT_FOUND'
