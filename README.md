# Order Management System (OMS)

A **Production-Grade Java 21 Spring Boot Application** with REST, SOAP, and GraphQL APIs, deployed on AWS using Terraform and managed via Shell Scripts.

---

##  Table of Contents

1. [Architecture Overview](#architecture-overview)
2. [Technology Stack](#technology-stack)
3. [Project Structure](#project-structure)
4. [Prerequisites](#prerequisites)
5. [Local Development Setup](#local-development-setup)
6. [AWS Infrastructure Setup](#aws-infrastructure-setup)
7. [Server Deployment (Step-by-Step)](#server-deployment-step-by-step)
8. [API Documentation](#api-documentation)
9. [Shell Scripts Reference](#shell-scripts-reference)
10. [Troubleshooting Guide](#troubleshooting-guide)
11. [Environment Variables](#environment-variables)

---

##  Architecture Overview

```

                              AWS CLOUD                                       
   
                           VPC (Default)                                    
                                                                            
                    
        EC2 (t3.medium)                 RDS PostgreSQL                
                                        (db.t3.small)                 
                                                     
        Spring Boot        5432           
        Application         oms_db                 
        (Java 21)                     - customers table          
                       - products table           
                                       - orders table             
        Port 8080                       - order_items table        
                    
                                                                         
   
                                                                            

                 
    
          INTERNET           
      (Postman / Browser)    
    
```

### Application Architecture

```

                    Spring Boot Application                            
                                                                       
                        
     REST API      GraphQL API      SOAP API                   
    /api/*          /graphql         /ws/*                     
                        
                                                                   
                                 
                                                                      
                                                     
                Service Layer                                        
               (Business Logic)                                       
                                                     
                                                                      
                                                     
                Repository                                           
                (Spring Data)                                        
                                                     
                                                                      
                                                     
                 JPA/Hibernate                                       
                                                     
                                                                      

                       
               
                 PostgreSQL   
                  Database    
               
```

### Data Model (Entity Relationship)

```
              
    CUSTOMER                  ORDER                 PRODUCT      
              
 id (PK)                 id (PK)                 id (PK)         
 name                    customer_id(FK)         name            
 email (UNIQUE)   status                  description     
 phone             1:N   total_amount            price           
 address                 order_date              stock_quantity  
 city                    last_updated            sku             
 country                       
 created_at                                               
 updated_at                       1:N                     
                       
                             ORDER_ITEM                    
                                          
                           id (PK)                         
                           order_id (FK)                   
                           product_id (FK) 
                           quantity                 N:1
                           price           
                          
```

---

##  Technology Stack

| Component          | Technology                          |
|--------------------|-------------------------------------|
| **Language**       | Java 21                             |
| **Framework**      | Spring Boot 3.2.1                   |
| **Database**       | PostgreSQL 15 (AWS RDS)             |
| **ORM**            | Spring Data JPA / Hibernate         |
| **REST API**       | Spring Web MVC                      |
| **GraphQL**        | Spring GraphQL                      |
| **SOAP**           | Spring Web Services + JAXB          |
| **API Docs**       | SpringDoc OpenAPI (Swagger)         |
| **Logging**        | Logback + SLF4J                     |
| **Build Tool**     | Maven                               |
| **Infrastructure** | Terraform                           |
| **Cloud**          | AWS (EC2 + RDS)                     |

---

##  Project Structure

```
CRUD-Java-21/

 src/
    main/
        java/com/example/oms/
           OmsApplication.java          # Main entry point
           config/
              WebServiceConfig.java    # SOAP configuration
           controller/                  # REST Controllers
              CustomerController.java
              ProductController.java
              OrderController.java
           resolver/
              GraphQLController.java   # GraphQL resolvers
           endpoint/
              OrderSoapEndpoint.java   # SOAP endpoint
           entity/                      # JPA Entities
              Customer.java
              Product.java
              Order.java
              OrderItem.java
           repository/                  # Data Access Layer
              CustomerRepository.java
              ProductRepository.java
              OrderRepository.java
           service/                     # Business Logic
              CustomerService.java
              ProductService.java
              OrderService.java
           dto/                         # Data Transfer Objects
           exception/                   # Exception handlers
        resources/
            application.yml              # Application configuration
            logback-spring.xml           # Logging configuration
            graphql/
               schema.graphqls          # GraphQL schema
            xsd/
                orders.xsd               # SOAP schema

 scripts/                                 # Shell scripts for ops
    common.sh                            # Shared variables
    build.sh                             # Build application
    start.sh                             # Start application
    stop.sh                              # Stop application
    status.sh                            # Check status
    logs.sh                              # View logs

 terraform/                               # Infrastructure as Code
    main.tf                              # Main Terraform config
    variables.tf                         # Input variables
    outputs.tf                           # Output values

 postman/
    OMS_Collection.json                  # Postman collection

 pom.xml                                  # Maven dependencies
 README.md                                # This file
```

---

##  Prerequisites

### For Local Development (Windows/Mac/Linux)
- **Java 21** (JDK) - [Download from Oracle](https://www.oracle.com/java/technologies/downloads/#java21)
- **Maven 3.8+** - [Download from Apache](https://maven.apache.org/download.cgi)
- **PostgreSQL 15** - [Download from PostgreSQL](https://www.postgresql.org/download/)
- **Git** - [Download from Git](https://git-scm.com/downloads)
- **Postman** - [Download from Postman](https://www.postman.com/downloads/)

### For AWS Deployment
- **AWS Account** with appropriate permissions
- **AWS CLI** configured with credentials
- **Terraform 1.0+** - [Download from HashiCorp](https://www.terraform.io/downloads)
- **SSH Key Pair** created in AWS

### Verify Installations
```bash
java -version      # Should show Java 21
mvn -version       # Should show Maven 3.8+
terraform -version # Should show Terraform 1.0+
aws --version      # Should show AWS CLI
```

---

##  Local Development Setup

### Step 1: Clone the Repository
```bash
git clone https://github.com/Gagan261011/CRUD-Java-21.git
cd CRUD-Java-21
```

### Step 2: Setup Local PostgreSQL Database

**Option A: Using pgAdmin or Command Line**
```sql
-- Connect to PostgreSQL as superuser
CREATE DATABASE oms_db;
CREATE USER oms_user WITH PASSWORD 'password123';
GRANT ALL PRIVILEGES ON DATABASE oms_db TO oms_user;
```

**Option B: Using Docker (Quick Setup)**
```bash
docker run --name postgres-oms -e POSTGRES_DB=oms_db -e POSTGRES_USER=postgres -e POSTGRES_PASSWORD=password -p 5432:5432 -d postgres:15
```

### Step 3: Set Environment Variables (Windows PowerShell)
```powershell
$env:DB_HOST="localhost"
$env:DB_PORT="5432"
$env:DB_NAME="oms_db"
$env:DB_USER="postgres"
$env:DB_PASSWORD="password"
```

### Step 4: Build the Application
```bash
mvn clean package -DskipTests
```

> **Note:** The first build will generate JAXB classes from the XSD file. If you see errors related to `com.example.oms.soap.gen`, run the build again.

### Step 5: Run the Application
```bash
java -jar target/oms-0.0.1-SNAPSHOT.jar
```

### Step 6: Verify Application is Running
Open browser and check:
- **Health Check:** http://localhost:8080/actuator/health
- **Swagger UI:** http://localhost:8080/swagger-ui.html
- **GraphiQL:** http://localhost:8080/graphiql
- **WSDL:** http://localhost:8080/ws/orders.wsdl

---

##  AWS Infrastructure Setup

### Step 1: Configure AWS CLI
```bash
aws configure
# Enter your AWS Access Key ID
# Enter your AWS Secret Access Key
# Enter region (e.g., us-east-1)
# Enter output format (json)
```

### Step 2: Create SSH Key Pair (if not exists)
```bash
# Via AWS Console: EC2  Key Pairs  Create Key Pair
# OR via CLI:
aws ec2 create-key-pair --key-name oms-key-pair --query 'KeyMaterial' --output text > oms-key-pair.pem
chmod 400 oms-key-pair.pem  # Linux/Mac only
```

### Step 3: Initialize Terraform
```bash
cd terraform
terraform init
```

### Step 4: Review the Terraform Plan
```bash
terraform plan -var="key_pair_name=oms-key-pair" -var="db_password=YourSecurePassword123!"
```

### Step 5: Apply Terraform Configuration
```bash
terraform apply -var="key_pair_name=oms-key-pair" -var="db_password=YourSecurePassword123!"
```

**When prompted, type `yes` to confirm.**

### Step 6: Note the Outputs
After successful apply, note down:
```
ec2_public_ip = "x.x.x.x"
rds_endpoint = "oms-db.xxxx.us-east-1.rds.amazonaws.com:5432"
rds_db_name = "oms_db"
rds_username = "postgres"
```

>  **IMPORTANT:** Wait 5-10 minutes for the EC2 user_data script to complete software installation.

---

##  Server Deployment (Step-by-Step)

### Step 1: SSH into EC2 Instance
```bash
# Linux/Mac
ssh -i oms-key-pair.pem ec2-user@<ec2_public_ip>

# Windows (PowerShell)
ssh -i oms-key-pair.pem ec2-user@<ec2_public_ip>
```

### Step 2: Verify Software Installation
```bash
java -version   # Should show Java 21
mvn -version    # Should show Maven
git --version   # Should show Git
```

If any tool is missing, wait a few more minutes or run:
```bash
sudo dnf install java-21-amazon-corretto-headless maven git -y
```

### Step 3: Clone the Repository
```bash
cd /opt
sudo git clone https://github.com/Gagan261011/CRUD-Java-21.git oms
sudo chown -R ec2-user:ec2-user /opt/oms
cd /opt/oms
```

### Step 4: Set Environment Variables
```bash
# Create environment file
cat > /opt/oms/.env << 'EOF'
export DB_HOST=<YOUR_RDS_ENDPOINT_WITHOUT_PORT>
export DB_PORT=5432
export DB_NAME=oms_db
export DB_USER=postgres
export DB_PASSWORD=<YOUR_DB_PASSWORD>
export LOG_PATH=/opt/oms/logs
export OMS_APP_DIR=/opt/oms
EOF

# Load environment variables
source /opt/oms/.env

# Add to bashrc for persistence
echo "source /opt/oms/.env" >> ~/.bashrc
```

**Example (replace with your actual values):**
```bash
export DB_HOST=oms-db.abc123xyz.us-east-1.rds.amazonaws.com
export DB_PORT=5432
export DB_NAME=oms_db
export DB_USER=postgres
export DB_PASSWORD=YourSecurePassword123!
```

### Step 5: Make Scripts Executable
```bash
chmod +x scripts/*.sh
```

### Step 6: Build the Application
```bash
./scripts/build.sh
```

**Expected Output:**
```
Starting Build Process for oms-service...
[INFO] Scanning for projects...
...
[INFO] BUILD SUCCESS
...
Build Successful!
```

### Step 7: Start the Application
```bash
./scripts/start.sh
```

**Expected Output:**
```
Starting oms-service...
Starting application with LOG_PATH=/opt/oms/logs
Application started successfully with PID 12345
Logs are being written to /opt/oms/logs
  - Application logs: /opt/oms/logs/application.log
  - Error logs: /opt/oms/logs/error.log
  - Startup logs: /opt/oms/logs/startup.log
```

### Step 8: Verify Application Status
```bash
./scripts/status.sh
```

### Step 9: Check Logs
```bash
./scripts/logs.sh
# Or manually:
tail -f /opt/oms/logs/application.log
```

### Step 10: Test the API
From your local machine, test:
```bash
curl http://<ec2_public_ip>:8080/actuator/health
```

**Expected Response:**
```json
{"status":"UP","components":{"db":{"status":"UP"},"diskSpace":{"status":"UP"}}}
```

---

##  API Documentation

### REST Endpoints

| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/customers` | Create a new customer |
| PUT | `/api/customers/{id}/address` | Update customer address |
| POST | `/api/products` | Create a new product |
| GET | `/api/orders/{id}` | Get order details |
| GET | `/api/orders/high-value?minAmount=X` | Get high-value orders |

### GraphQL Endpoints (POST /graphql)

**Query - Get Customer:**
```graphql
query {
  customer(id: 1) {
    name
    email
    orders {
      id
      totalAmount
      status
    }
  }
}
```

**Query - Search Products:**
```graphql
query {
  searchProducts(name: "Laptop") {
    name
    price
    stockQuantity
  }
}
```

**Mutation - Bulk Update Prices:**
```graphql
mutation {
  bulkUpdatePrice(percentage: 10.0)
}
```

### SOAP Endpoints (POST /ws)

**Place Order:**
```xml
<soapenv:Envelope xmlns:soapenv="http://schemas.xmlsoap.org/soap/envelope/" 
                  xmlns:gen="http://example.com/oms/soap/gen">
   <soapenv:Body>
      <gen:placeOrderRequest>
         <gen:customerId>1</gen:customerId>
         <gen:items>
            <gen:productId>1</gen:productId>
            <gen:quantity>2</gen:quantity>
         </gen:items>
      </gen:placeOrderRequest>
   </soapenv:Body>
</soapenv:Envelope>
```

---

##  Shell Scripts Reference

| Script | Purpose | Usage |
|--------|---------|-------|
| `build.sh` | Compile and package the application | `./scripts/build.sh` |
| `start.sh` | Start the application in background | `./scripts/start.sh` |
| `stop.sh` | Gracefully stop the application | `./scripts/stop.sh` |
| `status.sh` | Check if application is running | `./scripts/status.sh` |
| `logs.sh` | Tail application logs | `./scripts/logs.sh` |

---

##  Troubleshooting Guide

### Problem: "Permission denied" when running scripts
```bash
chmod +x scripts/*.sh
```

### Problem: Application fails to start - Database connection error
```bash
# Check if RDS is accessible from EC2
psql -h $DB_HOST -U $DB_USER -d $DB_NAME -c "SELECT 1"

# If connection fails, check:
# 1. Security group allows EC2 to connect to RDS on port 5432
# 2. Environment variables are set correctly
echo $DB_HOST
echo $DB_PASSWORD
```

### Problem: "Class not found: com.example.oms.soap.gen.XXX"
```bash
# JAXB classes are generated during build. Rebuild:
mvn clean package -DskipTests
```

### Problem: Application started but not accessible
```bash
# Check if application is listening
sudo netstat -tlnp | grep 8080

# Check EC2 Security Group allows inbound on port 8080

# Check application logs for errors
cat /opt/oms/logs/startup.log
cat /opt/oms/logs/error.log
```

### Problem: Out of Memory Error
```bash
# Edit start.sh and increase memory
JAVA_OPTS="-Xms512m -Xmx1024m"
```

### Problem: Logs not being created
```bash
# Ensure LOG_PATH is set and writable
mkdir -p /opt/oms/logs
chmod 755 /opt/oms/logs
export LOG_PATH=/opt/oms/logs
```

### View All Logs
```bash
# Application logs
tail -100 /opt/oms/logs/application.log

# Error logs only
tail -100 /opt/oms/logs/error.log

# Startup/Console output
tail -100 /opt/oms/logs/startup.log
```

---

##  Environment Variables

| Variable | Description | Default | Required |
|----------|-------------|---------|----------|
| `DB_HOST` | Database hostname | localhost | Yes (for AWS) |
| `DB_PORT` | Database port | 5432 | No |
| `DB_NAME` | Database name | oms_db | No |
| `DB_USER` | Database username | postgres | No |
| `DB_PASSWORD` | Database password | password | Yes |
| `LOG_PATH` | Directory for log files | /opt/oms/logs | No |
| `OMS_APP_DIR` | Application directory | /opt/oms | No |

---

##  Cleanup (Destroy AWS Resources)

To avoid AWS charges, destroy resources when done:
```bash
cd terraform
terraform destroy -var="key_pair_name=oms-key-pair" -var="db_password=YourSecurePassword123!"
```

---

##  Support

If you encounter issues:
1. Check the [Troubleshooting Guide](#troubleshooting-guide)
2. Review logs in `/opt/oms/logs/`
3. Verify environment variables are set correctly
4. Ensure AWS Security Groups allow required traffic

---

**Author:** Generated for Production Deployment  
**Version:** 1.0.0  
**Last Updated:** January 2026
