output "ec2_public_ip" {
  value = aws_instance.app_server.public_ip
}

output "rds_endpoint" {
  value = aws_db_instance.default.endpoint
}

output "rds_username" {
  value = aws_db_instance.default.username
}

output "rds_db_name" {
  value = aws_db_instance.default.db_name
}
