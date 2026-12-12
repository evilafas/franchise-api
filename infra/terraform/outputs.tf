output "api_url" {
  description = "URL pública de la API."
  value       = "https://${azurerm_container_app.api.ingress[0].fqdn}"
}

output "swagger_url" {
  description = "Documentación interactiva de la API."
  value       = "https://${azurerm_container_app.api.ingress[0].fqdn}/swagger-ui.html"
}

output "mongodb_uri" {
  description = "Cadena de conexión a Atlas (secreta: terraform output -raw mongodb_uri)."
  value       = local.mongodb_uri
  sensitive   = true
}
