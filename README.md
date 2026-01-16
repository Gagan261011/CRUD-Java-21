# Order Management System (OMS)

A Production-Grade Java 21 Spring Boot Application with REST, SOAP, and GraphQL APIs.

## Features

- **10 Real-World Use Cases** ensuring comprehensive CRUD coverage.
- **REST API** (Customers, Products, Orders) with OpenAPI documentation.
- **GraphQL API** (Queries and Mutations) for flexible data fetching.
- **SOAP API** (Order Processing) for legacy integration.
- **Database:** Amazon RDS (PostgreSQL).
- **Log Management:** Structured logging with Logback (Application, Error, Audit logs).
- **Infrastructure:** Terraform-provisioned AWS EC2 & RDS.
- **Deployment:** Pure Shell Scripts (No Docker/K8s).

## Prerequisites

- Java 21
- Maven
- Terraform
- AWS Account

## Project Structure

`
 src
    main
       java/com/example/oms    # Source Code
       resources               # Configs, GraphQL Schema, XSD
 scripts                         # Operations Scripts
 terraform                       # Infrastructure as Code
 postman                         # API Collection
 pom.xml                         # Dependencies
`

## 1. Local Setup & Testing

1.  **Configure Database:**
    Ensure you have a local PostgreSQL running or update pplication.yml / env vars.
    `ash
    export DB_HOST=localhost
    export DB_PORT=5432
    export DB_NAME=oms_db
    export DB_USER=postgres
    export DB_PASSWORD=password
    `

2.  **Build Application:**
    `ash
    ./scripts/build.sh
    `

3.  **Start Application:**
    `ash
    ./scripts/start.sh
    `

4.  **Verify:**
    - Health: http://localhost:8080/actuator/health (if enabled)
    - Swagger UI: http://localhost:8080/swagger-ui.html
    - GraphiQL: http://localhost:8080/graphiql
    - WSDL: http://localhost:8080/ws/orders.wsdl

5.  **Test APIs:**
    Import postman/OMS_Collection.json into Postman and run request against localhost.

## 2. Infrastructure Provisioning (AWS)

1.  **Initialize Terraform:**
    `ash
    cd terraform
    terraform init
    `

2.  **Apply Configuration:**
    `ash
    terraform apply -var="key_pair_name=my-key" -var="db_password=securepassword"
    `
    *Note: Ensure you have your AWS credentials configured.*

3.  **Outputs:**
    Capture the ec2_public_ip and ds_endpoint from the output.

## 3. Server Deployment Workflow

1.  **Commit Code:** Ensure all changes are in your Git repository.

2.  **SSH into Server:**
    `ash
    ssh -i my-key.pem ec2-user@<ec2_public_ip>
    `

3.  **Clone Repository:**
    `ash
    git clone https://github.com/your-repo/oms-project.git
    cd oms-project
    `

4.  **Configure Environment:**
    `ash
    export DB_HOST=<rds_endpoint>
    export DB_PASSWORD=<securepassword>
    # Add other vars as needed
    `

5.  **Build & Run:**
    `ash
    chmod +x scripts/*.sh
    ./scripts/build.sh
    ./scripts/start.sh
    `

6.  **Check Status:**
    `ash
    ./scripts/status.sh
    tail -f logs/application.log
    `

## 4. API Endpoints Overview

| Method | Type | Endpoint | Description |
|--------|------|----------|-------------|
| POST | REST | /api/customers | Create Customer |
| PUT | REST | /api/customers/{id}/address | Update Address |
| POST | REST | /api/products | Create Product |
| GET | REST | /api/orders/{id} | Get Order |
| GET | REST | /api/orders/high-value | High Value Orders |
| POST | SOAP | /ws | Place Order |
| POST | SOAP | /ws | Update Order Status |
| QUERY | GQL | /graphql | Get Customer Profile |
| QUERY | GQL | /graphql | Search Products |
| MUTATION | GQL | /graphql | Bulk Update Prices |
