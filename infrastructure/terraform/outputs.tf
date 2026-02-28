output "rds_endpoint" {
  description = "URL de conexao do banco de dados Postgres"
  value       = aws_db_instance.postgres.endpoint
}

output "ecr_repository_urls" {
  description = "URLs dos repositorios Docker no ECR"
  value       = { for k, v in aws_ecr_repository.microservices : k => v.repository_url }
}
