resource "mongodbatlas_project" "this" {
  name   = var.name
  org_id = var.atlas_org_id
}

# Cluster compartido gratuito (M0), alojado en Azure.
resource "mongodbatlas_advanced_cluster" "this" {
  project_id   = mongodbatlas_project.this.id
  name         = "${var.name}-cluster"
  cluster_type = "REPLICASET"

  replication_specs = [{
    region_configs = [{
      provider_name         = "TENANT"
      backing_provider_name = "AZURE"
      region_name           = var.atlas_region
      priority              = 7
      electable_specs = {
        instance_size = "M0"
      }
    }]
  }]
}

# Sin caracteres especiales para que la contraseña viaje en la URI sin codificar.
resource "random_password" "db" {
  length  = 32
  special = false
}

resource "mongodbatlas_database_user" "api" {
  project_id         = mongodbatlas_project.this.id
  username           = "${var.name}-app"
  password           = random_password.db.result
  auth_database_name = "admin"

  # Mínimo privilegio: solo lee y escribe (y crea índices) en su base de datos.
  roles {
    role_name     = "readWrite"
    database_name = local.database
  }
}

resource "mongodbatlas_project_ip_access_list" "api" {
  project_id = mongodbatlas_project.this.id
  cidr_block = var.allowed_cidr
  comment    = "Acceso de la API desplegada en Azure Container Apps"
}

locals {
  database = "franchises"
  # mongodb+srv://host  ->  mongodb+srv://usuario:clave@host/franchises?...
  mongodb_uri = format(
    "mongodb+srv://%s:%s@%s/%s?retryWrites=true&w=majority",
    mongodbatlas_database_user.api.username,
    random_password.db.result,
    trimprefix(mongodbatlas_advanced_cluster.this.connection_strings.standard_srv, "mongodb+srv://"),
    local.database,
  )
}
