variable "atlas_org_id" {
  description = "ID de la organización de MongoDB Atlas donde se crea el proyecto."
  type        = string
}

variable "name" {
  description = "Prefijo de nombres para todos los recursos."
  type        = string
  default     = "franchise-api"
}

variable "location" {
  description = "Región de Azure."
  type        = string
  default     = "eastus2"
}

variable "atlas_region" {
  description = "Región de Atlas (en Azure) para el cluster M0. Debe ser cercana a la de la API."
  type        = string
  default     = "US_EAST_2"
}

variable "image" {
  description = "Imagen de la API publicada en GitHub Container Registry."
  type        = string
  default     = "ghcr.io/evilafas/franchise-api:latest"
}

variable "allowed_cidr" {
  description = <<-EOT
    Rango de IPs que Atlas deja conectar. Container Apps (plan de consumo) no tiene
    una IP de salida fija, así que por defecto se abre a todo; el acceso queda
    protegido por usuario y contraseña aleatoria de 32 caracteres, sobre TLS.
  EOT
  type        = string
  default     = "0.0.0.0/0"
}
