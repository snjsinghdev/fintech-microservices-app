# PowerShell Setup Script for FinTech SAGA Microservices
# Run this script to set up the complete development environment

Write-Host "=====================================" -ForegroundColor Cyan
Write-Host "FinTech SAGA Microservices Setup" -ForegroundColor Cyan
Write-Host "=====================================" -ForegroundColor Cyan
Write-Host ""

# Check prerequisites
Write-Host "Checking prerequisites..." -ForegroundColor Yellow

# Check Docker
try {
    $dockerVersion = docker --version
    Write-Host "✓ Docker: $dockerVersion" -ForegroundColor Green
} catch {
    Write-Host "✗ Docker is not installed or not in PATH" -ForegroundColor Red
    Write-Host "  Please install Docker Desktop from https://www.docker.com/products/docker-desktop" -ForegroundColor Yellow
    exit 1
}

# Check Java
try {
    $javaVersion = java -version 2>&1 | Select-String "version" | Select-Object -First 1
    Write-Host "✓ Java: $javaVersion" -ForegroundColor Green
} catch {
    Write-Host "✗ Java is not installed or not in PATH" -ForegroundColor Red
    Write-Host "  Please install Java 17+ from https://adoptium.net/" -ForegroundColor Yellow
    exit 1
}

# Check Maven
try {
    $mavenVersion = mvn --version | Select-String "Apache Maven" | Select-Object -First 1
    Write-Host "✓ Maven: $mavenVersion" -ForegroundColor Green
} catch {
    Write-Host "✗ Maven is not installed or not in PATH" -ForegroundColor Red
    Write-Host "  Please install Maven from https://maven.apache.org/download.cgi" -ForegroundColor Yellow
    exit 1
}

# Check Node.js
try {
    $nodeVersion = node --version
    Write-Host "✓ Node.js: $nodeVersion" -ForegroundColor Green
} catch {
    Write-Host "✗ Node.js is not installed or not in PATH" -ForegroundColor Red
    Write-Host "  Please install Node.js 18+ from https://nodejs.org/" -ForegroundColor Yellow
    exit 1
}

Write-Host ""
Write-Host "All prerequisites met!" -ForegroundColor Green
Write-Host ""

# Ask user what to set up
Write-Host "What would you like to set up?" -ForegroundColor Cyan
Write-Host "1. Infrastructure only (PostgreSQL, Redis, RabbitMQ)"
Write-Host "2. Infrastructure + Backend services"
Write-Host "3. Full stack (Infrastructure + Backend + Frontend)"
Write-Host "4. Database setup only"
$choice = Read-Host "Enter choice (1-4)"

switch ($choice) {
    "1" {
        Write-Host ""
        Write-Host "Starting infrastructure services..." -ForegroundColor Yellow
        docker-compose -f docker/docker-compose.infrastructure.yml up -d
        
        Write-Host ""
        Write-Host "Waiting for services to be healthy..." -ForegroundColor Yellow
        Start-Sleep -Seconds 10
        
        Write-Host ""
        Write-Host "Infrastructure services started!" -ForegroundColor Green
        Write-Host "  PostgreSQL:  localhost:5432" -ForegroundColor White
        Write-Host "  Redis:       localhost:6379" -ForegroundColor White
        Write-Host "  RabbitMQ:    localhost:5672 (Management UI: http://localhost:15672)" -ForegroundColor White
        Write-Host ""
        Write-Host "Next steps:" -ForegroundColor Cyan
        Write-Host "  1. Run database setup: .\setup.ps1 and choose option 4" -ForegroundColor White
        Write-Host "  2. Start backend services manually or use Docker Compose" -ForegroundColor White
    }
    
    "2" {
        Write-Host ""
        Write-Host "Starting infrastructure..." -ForegroundColor Yellow
        docker-compose -f docker/docker-compose.infrastructure.yml up -d
        
        Write-Host "Waiting for infrastructure..." -ForegroundColor Yellow
        Start-Sleep -Seconds 15
        
        Write-Host ""
        Write-Host "Setting up databases..." -ForegroundColor Yellow
        
        # Run database scripts
        $env:PGPASSWORD = "postgres"
        psql -h localhost -U postgres -p 5432 -f database/scripts/01-create-databases.sql
        psql -h localhost -U postgres -p 5432 -f database/scripts/02-auth-schema.sql
        psql -h localhost -U postgres -p 5432 -f database/scripts/03-transaction-schema.sql
        psql -h localhost -U postgres -p 5432 -f database/scripts/04-account-schema.sql
        psql -h localhost -U postgres -p 5432 -f database/scripts/05-notification-schema.sql
        psql -h localhost -U postgres -p 5432 -f database/scripts/06-saga-schema.sql
        psql -h localhost -U postgres -p 5432 -f database/scripts/07-seed-data.sql
        
        Write-Host ""
        Write-Host "Building and starting backend services..." -ForegroundColor Yellow
        docker-compose -f docker/docker-compose.yml up -d --build
        
        Write-Host ""
        Write-Host "Backend services started!" -ForegroundColor Green
        Write-Host "  API Gateway:         http://localhost:8080" -ForegroundColor White
        Write-Host "  Auth Service:        http://localhost:8081" -ForegroundColor White
        Write-Host "  Transaction Service: http://localhost:8082" -ForegroundColor White
        Write-Host "  Account Service:     http://localhost:8083" -ForegroundColor White
        Write-Host "  Notification Service: http://localhost:8084" -ForegroundColor White
        Write-Host "  SAGA Orchestrator:   http://localhost:8085" -ForegroundColor White
    }
    
    "3" {
        Write-Host ""
        Write-Host "Starting full stack..." -ForegroundColor Yellow
        Write-Host "This will take several minutes..." -ForegroundColor Yellow
        
        # Start infrastructure
        docker-compose -f docker/docker-compose.infrastructure.yml up -d
        Start-Sleep -Seconds 15
        
        # Setup databases
        Write-Host "Setting up databases..." -ForegroundColor Yellow
        $env:PGPASSWORD = "postgres"
        psql -h localhost -U postgres -p 5432 -f database/scripts/01-create-databases.sql
        psql -h localhost -U postgres -p 5432 -f database/scripts/02-auth-schema.sql
        psql -h localhost -U postgres -p 5432 -f database/scripts/03-transaction-schema.sql
        psql -h localhost -U postgres -p 5432 -f database/scripts/04-account-schema.sql
        psql -h localhost -U postgres -p 5432 -f database/scripts/05-notification-schema.sql
        psql -h localhost -U postgres -p 5432 -f database/scripts/06-saga-schema.sql
        psql -h localhost -U postgres -p 5432 -f database/scripts/07-seed-data.sql
        
        # Build and start all services
        docker-compose -f docker/docker-compose.yml up -d --build
        
        Write-Host ""
        Write-Host "Full stack started!" -ForegroundColor Green
        Write-Host "  Frontend:     http://localhost:4200" -ForegroundColor White
        Write-Host "  API Gateway:  http://localhost:8080" -ForegroundColor White
        Write-Host "  Swagger UI:   http://localhost:8080/swagger-ui.html" -ForegroundColor White
        Write-Host ""
        Write-Host "Demo Credentials:" -ForegroundColor Cyan
        Write-Host "  Admin:   admin@fintech.demo / Demo123!" -ForegroundColor White
        Write-Host "  Manager: manager@fintech.demo / Demo123!" -ForegroundColor White
        Write-Host "  User:    user@fintech.demo / Demo123!" -ForegroundColor White
    }
    
    "4" {
        Write-Host ""
        Write-Host "Setting up databases..." -ForegroundColor Yellow
        Write-Host "Make sure PostgreSQL is running on localhost:5432" -ForegroundColor Yellow
        Write-Host ""
        
        $continue = Read-Host "Continue? (y/n)"
        if ($continue -eq "y") {
            $env:PGPASSWORD = "postgres"
            
            Write-Host "Creating databases..." -ForegroundColor Yellow
            psql -h localhost -U postgres -p 5432 -f database/scripts/01-create-databases.sql
            
            Write-Host "Creating schemas..." -ForegroundColor Yellow
            psql -h localhost -U postgres -p 5432 -f database/scripts/02-auth-schema.sql
            psql -h localhost -U postgres -p 5432 -f database/scripts/03-transaction-schema.sql
            psql -h localhost -U postgres -p 5432 -f database/scripts/04-account-schema.sql
            psql -h localhost -U postgres -p 5432 -f database/scripts/05-notification-schema.sql
            psql -h localhost -U postgres -p 5432 -f database/scripts/06-saga-schema.sql
            
            Write-Host "Seeding demo data..." -ForegroundColor Yellow
            psql -h localhost -U postgres -p 5432 -f database/scripts/07-seed-data.sql
            
            Write-Host ""
            Write-Host "Database setup complete!" -ForegroundColor Green
        }
    }
    
    default {
        Write-Host "Invalid choice" -ForegroundColor Red
        exit 1
    }
}

Write-Host ""
Write-Host "=====================================" -ForegroundColor Cyan
Write-Host "Setup Complete!" -ForegroundColor Green
Write-Host "=====================================" -ForegroundColor Cyan
Write-Host ""
Write-Host "Useful Commands:" -ForegroundColor Cyan
Write-Host "  View logs:        docker-compose -f docker/docker-compose.yml logs -f" -ForegroundColor White
Write-Host "  Stop services:    docker-compose -f docker/docker-compose.yml down" -ForegroundColor White
Write-Host "  Restart service:  docker-compose -f docker/docker-compose.yml restart <service-name>" -ForegroundColor White
Write-Host "  Check health:     curl http://localhost:8080/actuator/health" -ForegroundColor White
Write-Host ""
Write-Host "Documentation:" -ForegroundColor Cyan
Write-Host "  README.md           - Project overview and setup guide" -ForegroundColor White
Write-Host "  ARCHITECTURE.md     - Technical architecture deep dive" -ForegroundColor White
Write-Host "  PROJECT_STRUCTURE.md - Complete project structure and templates" -ForegroundColor White
Write-Host ""
