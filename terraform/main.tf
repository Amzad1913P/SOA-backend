terraform {
  required_version = ">= 1.5.0"

  required_providers {
    aws = {
      source  = "hashicorp/aws"
      version = "~> 5.0"
    }
  }
}

# -------------------------------
# AWS PROVIDER
# -------------------------------

provider "aws" {
  region = "us-east-1"
}

# -------------------------------
# DEFAULT VPC AND SUBNET
# -------------------------------

data "aws_vpc" "default" {
  default = true
}

data "aws_subnets" "default" {
  filter {
    name   = "vpc-id"
    values = [data.aws_vpc.default.id]
  }
}

# -------------------------------
# UBUNTU 22.04 AMI
# -------------------------------

data "aws_ami" "ubuntu" {
  most_recent = true
  owners      = ["099720109477"]

  filter {
    name   = "name"
    values = ["ubuntu/images/hvm-ssd/ubuntu-jammy-22.04-amd64-server-*"]
  }

  filter {
    name   = "architecture"
    values = ["x86_64"]
  }

  filter {
    name   = "virtualization-type"
    values = ["hvm"]
  }
}

# -------------------------------
# SECURITY GROUP
# -------------------------------

resource "aws_security_group" "soa_sg" {
  name        = "soa-backend-security-group"
  description = "Allow SSH and API Gateway access to SOA backend"
  vpc_id      = data.aws_vpc.default.id

  ingress {
    description = "SSH / EC2 Instance Connect"
    from_port   = 22
    to_port     = 22
    protocol    = "tcp"
    cidr_blocks = ["0.0.0.0/0"]
  }

  ingress {
    description = "API Gateway"
    from_port   = 8000
    to_port     = 8000
    protocol    = "tcp"
    cidr_blocks = ["0.0.0.0/0"]
  }

  egress {
    from_port   = 0
    to_port     = 0
    protocol    = "-1"
    cidr_blocks = ["0.0.0.0/0"]
  }

  tags = {
    Name = "SOA-Backend-SG"
  }
}

# -------------------------------
# EC2 INSTANCE
# -------------------------------

resource "aws_instance" "soa_backend" {
  ami                         = data.aws_ami.ubuntu.id
  instance_type               = "t3.medium"
  subnet_id                   = data.aws_subnets.default.ids[0]
  vpc_security_group_ids      = [aws_security_group.soa_sg.id]
  associate_public_ip_address = true
  user_data_replace_on_change = true

  root_block_device {
    volume_size           = 20
    volume_type           = "gp3"
    delete_on_termination = true
  }

  user_data = <<-EOF
    #!/bin/bash

    set -Eeuo pipefail

    exec > >(tee -a /var/log/soa-deployment.log) 2>&1

    trap 'rc=$?; echo "DEPLOYMENT FAILED at line $LINENO (exit code $rc)"; exit "$rc"' ERR

    echo "========== SOA DEPLOYMENT STARTED =========="

    # 1. Add 3GB swap to absorb Maven builds + multiple JVM containers on t3.medium
    if [ ! -f /swapfile ]; then
      fallocate -l 3G /swapfile
      chmod 600 /swapfile
      mkswap /swapfile
      swapon /swapfile
      echo '/swapfile none swap sw 0 0' >> /etc/fstab
    fi
    free -h

    # 2. Install Docker, Compose v2, Git, and curl
    apt-get update -y
    apt-get install -y \
      docker.io \
      docker-compose-v2 \
      git \
      curl

    systemctl enable --now docker
    usermod -aG docker ubuntu || true

    # 3. Clone repository from main branch
    mkdir -p /opt/soa
    rm -rf /opt/soa/SOA-backend
    git clone --depth 1 --branch main \
      https://github.com/Amzad1913P/SOA-backend.git \
      /opt/soa/SOA-backend

    cd /opt/soa/SOA-backend

    # 4. Ensure .env has required DB & JVM settings (preserving repo .env if already populated)
    touch .env
    grep -q '^POSTGRES_DB=' .env || echo 'POSTGRES_DB=soa_db' >> .env
    grep -q '^POSTGRES_USER=' .env || echo 'POSTGRES_USER=soa_user' >> .env
    grep -q '^POSTGRES_PASSWORD=' .env || echo 'POSTGRES_PASSWORD=soa_password' >> .env
    grep -q '^JAVA_TOOL_OPTIONS=' .env || echo 'JAVA_TOOL_OPTIONS=-Xms128m -Xmx256m -XX:+UseSerialGC' >> .env

    # 5. Build service images from their exact folders
    echo "========== BUILDING SERVICE IMAGES =========="
    docker build -t soa-eureka-server ./MS-EUREKA-SERVER
    docker build -t soa-ms1 ./ms1.1
    docker build -t soa-ms-course ./ms-course
    docker build -t soa-ms-enrol ./ms-enrol
    docker build -t soa-ms-payment ./ms-payment
    docker build -t soa-api-gateway ./MS-API-GATEWAY

    # 6. Validate compose config and start stack
    docker compose config -q

    echo "========== STARTING CONTAINERS =========="
    docker compose up -d

    # 7. Wait for API Gateway to respond on port 8000
    echo "Waiting for API Gateway on port 8000..."
    READY=0
    for attempt in $(seq 1 60); do
      HTTP_CODE=$(curl \
        --connect-timeout 3 \
        --max-time 5 \
        -sS \
        -o /dev/null \
        -w "%%{http_code}" \
        http://127.0.0.1:8000/ || true)

      if [ -n "$HTTP_CODE" ] && [ "$HTTP_CODE" != "000" ]; then
        READY=1
        break
      fi

      echo "Gateway not ready. Attempt $attempt/60"
      sleep 5
    done

    if [ "$READY" -ne 1 ]; then
      echo "API Gateway failed to respond."
      docker compose ps
      docker compose logs --tail=100
      exit 1
    fi

    echo "========== CONTAINER STATUS =========="
    docker compose ps

    echo "========== SOA DEPLOYMENT COMPLETED =========="
  EOF

  tags = {
    Name = "SOA-Backend-Server"
  }
}

# -------------------------------
# OUTPUTS
# -------------------------------

output "instance_id" {
  description = "EC2 Instance ID"
  value       = aws_instance.soa_backend.id
}

output "public_ip" {
  description = "EC2 Public IP"
  value       = aws_instance.soa_backend.public_ip
}

output "api_gateway_url" {
  description = "API Gateway URL"
  value       = "http://${aws_instance.soa_backend.public_ip}:8000"
}