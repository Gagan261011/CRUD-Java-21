variable "aws_region" {
  description = "AWS Region"
  default     = "us-east-1"
}

variable "db_username" {
  description = "Database master username"
  default     = "postgres"
}

variable "db_password" {
  description = "Database master password"
  sensitive   = true
}

variable "key_pair_name" {
  description = "Name of the SSH key pair"
}
