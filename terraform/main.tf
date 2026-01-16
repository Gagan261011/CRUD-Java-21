provider "aws" {
  region = var.aws_region
}

# --- VPC & Networking (Using Default VPC for simplicity, in Prod custom VPC is better but scope limits complexity) ---
data "aws_vpc" "default" {
  default = true
}

data "aws_subnets" "default" {
  filter {
    name   = "vpc-id"
    values = [data.aws_vpc.default.id]
  }
}

# --- Security Groups ---

resource "aws_security_group" "app_sg" {
  name        = "oms-app-sg"
  description = "Security group for Spring Boot App"
  vpc_id      = data.aws_vpc.default.id

  ingress {
    from_port   = 22
    to_port     = 22
    protocol    = "tcp"
    cidr_blocks = ["0.0.0.0/0"] # In real world, restrict this IP
  }

  ingress {
    from_port   = 8080
    to_port     = 8080
    protocol    = "tcp"
    cidr_blocks = ["0.0.0.0/0"]
  }

  egress {
    from_port   = 0
    to_port     = 0
    protocol    = "-1"
    cidr_blocks = ["0.0.0.0/0"]
  }
}

resource "aws_security_group" "db_sg" {
  name        = "oms-db-sg"
  description = "Security group for RDS"
  vpc_id      = data.aws_vpc.default.id

  ingress {
    from_port       = 5432
    to_port         = 5432
    protocol        = "tcp"
    security_groups = [aws_security_group.app_sg.id]
  }
}

# --- RDS Database ---

resource "aws_db_instance" "default" {
  allocated_storage      = 20
  max_allocated_storage  = 50
  db_name                = "oms_db"
  engine                 = "postgres"
  engine_version         = "15.4"
  instance_class         = "db.t3.small"
  username               = var.db_username
  password               = var.db_password
  parameter_group_name   = "default.postgres15"
  skip_final_snapshot    = true
  publicly_accessible    = false
  vpc_security_group_ids = [aws_security_group.db_sg.id]
}

# --- EC2 Instance ---

resource "aws_instance" "app_server" {
  ami           = "ami-0230bd60aa48260c6" # Amazon Linux 2023 AMI (us-east-1). CHANGE based on region!
  instance_type = "t3.medium"
  key_name      = var.key_pair_name
  vpc_security_group_ids = [aws_security_group.app_sg.id]

  user_data = <<-EOF
              #!/bin/bash
              dnf update -y
              # Install Java 21
              dnf install java-21-amazon-corretto-headless -y
              # Install Maven
              dnf install maven -y
              # Install Git
              dnf install git -y
              # Install Postgres client
              dnf install postgresql15 -y
              
              # Create app directory
              mkdir -p /opt/oms
              chown ec2-user:ec2-user /opt/oms
              
              # Set up verify script
              echo "Java Version:" > /home/ec2-user/install_verify.txt
              java -version >> /home/ec2-user/install_verify.txt 2>&1
              echo "Maven Version:" >> /home/ec2-user/install_verify.txt
              mvn -version >> /home/ec2-user/install_verify.txt 2>&1
              EOF

  tags = {
    Name = "OMS-App-Server"
  }
}
