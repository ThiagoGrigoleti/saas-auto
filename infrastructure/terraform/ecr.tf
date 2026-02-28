locals {
  services = [
    "api-gateway",
    "auth-service",
    "inventory-service",
    "lead-service",
    "financial-service"
  ]
}

resource "aws_ecr_repository" "microservices" {
  for_each             = toset(local.services)
  name                 = "vehicle-dealer/${each.key}"
  image_tag_mutability = "MUTABLE"

  image_scanning_configuration {
    scan_on_push = true
  }
}
