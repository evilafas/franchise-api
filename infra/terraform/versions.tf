terraform {
  required_version = ">= 1.9"

  required_providers {
    azurerm = {
      source  = "hashicorp/azurerm"
      version = "~> 4.0"
    }
    mongodbatlas = {
      source  = "mongodb/mongodbatlas"
      version = "~> 2.0"
    }
    random = {
      source  = "hashicorp/random"
      version = "~> 3.6"
    }
  }

  # Estado local (ignorado por Git): contiene la contraseña de la base de datos.
}

# La suscripción se toma de ARM_SUBSCRIPTION_ID y la sesión de `az login`.
provider "azurerm" {
  features {}

  # Por defecto el proveedor registra decenas de servicios que no usamos, y en una
  # suscripción nueva eso tarda varios minutos. Solo se registran los necesarios.
  resource_provider_registrations = "none"
  resource_providers_to_register = [
    "Microsoft.App",
    "Microsoft.OperationalInsights",
  ]
}

# Las llaves se toman de MONGODB_ATLAS_PUBLIC_KEY y MONGODB_ATLAS_PRIVATE_KEY.
provider "mongodbatlas" {}
