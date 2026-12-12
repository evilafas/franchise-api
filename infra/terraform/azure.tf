resource "azurerm_resource_group" "this" {
  name     = "rg-${var.name}"
  location = var.location
}

# Logs de la API (retención mínima; los primeros 5 GB/mes no tienen costo).
resource "azurerm_log_analytics_workspace" "this" {
  name                = "log-${var.name}"
  location            = azurerm_resource_group.this.location
  resource_group_name = azurerm_resource_group.this.name
  sku                 = "PerGB2018"
  retention_in_days   = 30
}

resource "azurerm_container_app_environment" "this" {
  name                       = "cae-${var.name}"
  location                   = azurerm_resource_group.this.location
  resource_group_name        = azurerm_resource_group.this.name
  log_analytics_workspace_id = azurerm_log_analytics_workspace.this.id
}

resource "azurerm_container_app" "api" {
  name                         = var.name
  container_app_environment_id = azurerm_container_app_environment.this.id
  resource_group_name          = azurerm_resource_group.this.name
  revision_mode                = "Single"

  # La URI incluye la contraseña: se guarda como secreto, no como variable en claro.
  secret {
    name  = "mongodb-uri"
    value = local.mongodb_uri
  }

  ingress {
    external_enabled = true
    target_port      = 8080
    transport        = "auto"

    traffic_weight {
      latest_revision = true
      percentage      = 100
    }
  }

  template {
    # Escala a cero sin tráfico: costo nulo en reposo (la primera petición tarda unos segundos).
    min_replicas = 0
    max_replicas = 1

    container {
      name   = "api"
      image  = var.image
      cpu    = 0.5
      memory = "1Gi"

      env {
        name        = "MONGODB_URI"
        secret_name = "mongodb-uri"
      }

      startup_probe {
        transport               = "HTTP"
        port                    = 8080
        path                    = "/actuator/health/liveness"
        interval_seconds        = 5
        failure_count_threshold = 20
      }

      liveness_probe {
        transport = "HTTP"
        port      = 8080
        path      = "/actuator/health/liveness"
      }

      readiness_probe {
        transport = "HTTP"
        port      = 8080
        path      = "/actuator/health/readiness"
      }
    }
  }

  # La base y su usuario deben existir antes de que arranque la API.
  depends_on = [
    mongodbatlas_database_user.api,
    mongodbatlas_project_ip_access_list.api,
  ]
}
