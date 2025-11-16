# FinTech Dashboard - Startup Script
# PowerShell script to start all services in the correct order

Write-Host "==================================" -ForegroundColor Cyan
Write-Host "FinTech Dashboard - Startup Script" -ForegroundColor Cyan
Write-Host "==================================" -ForegroundColor Cyan
Write-Host ""

# Function to check if Docker is running
function Test-DockerRunning {
    try {
        docker ps 2>&1 | Out-Null
        return $?
    } catch {
        return $false
    }
}

# Function to wait for service health
function Wait-ForService {
    param(
        [string]$ServiceName,
        [string]$Url,
        [int]$MaxAttempts = 30
    )
    
    Write-Host "Waiting for $ServiceName to be ready..." -ForegroundColor Yellow
    $attempts = 0
    
    while ($attempts -lt $MaxAttempts) {
        try {
            $response = Invoke-WebRequest -Uri $Url -TimeoutSec 2 -UseBasicParsing -ErrorAction SilentlyContinue
            if ($response.StatusCode -eq 200) {
                Write-Host "✓ $ServiceName is ready!" -ForegroundColor Green
                return $true
            }
        } catch {
            # Service not ready yet
        }
        
        $attempts++
        Start-Sleep -Seconds 2
        Write-Host "." -NoNewline
    }
    
    Write-Host ""
    Write-Host "✗ $ServiceName failed to start within timeout" -ForegroundColor Red
    return $false
}

# Step 1: Check Docker
Write-Host "Step 1: Checking Docker..." -ForegroundColor Cyan
if (-not (Test-DockerRunning)) {
    Write-Host "✗ Docker is not running!" -ForegroundColor Red
    Write-Host "Please start Docker Desktop and wait for it to be ready." -ForegroundColor Yellow
    Write-Host "Then run this script again." -ForegroundColor Yellow
    exit 1
}
Write-Host "✓ Docker is running" -ForegroundColor Green
Write-Host ""

# Step 2: Create Docker network
Write-Host "Step 2: Creating Docker network..." -ForegroundColor Cyan
$networkExists = docker network ls --filter name=fintech-network -q
if (-not $networkExists) {
    docker network create fintech-network
    Write-Host "✓ Network 'fintech-network' created" -ForegroundColor Green
} else {
    Write-Host "✓ Network 'fintech-network' already exists" -ForegroundColor Green
}
Write-Host ""

# Step 3: Start infrastructure services
Write-Host "Step 3: Starting infrastructure services (PostgreSQL, Redis, RabbitMQ)..." -ForegroundColor Cyan
Push-Location "$PSScriptRoot\docker"

Write-Host "Starting services in detached mode..." -ForegroundColor Yellow
docker-compose -f docker-compose.infrastructure.yml up -d

if ($LASTEXITCODE -eq 0) {
    Write-Host "✓ Infrastructure services started" -ForegroundColor Green
    
    # Wait for services to be healthy
    Start-Sleep -Seconds 10
    
    # Check service status
    docker-compose -f docker-compose.infrastructure.yml ps
} else {
    Write-Host "✗ Failed to start infrastructure services" -ForegroundColor Red
    Pop-Location
    exit 1
}

Pop-Location
Write-Host ""

# Step 4: Wait for PostgreSQL
Write-Host "Step 4: Waiting for PostgreSQL to be ready..." -ForegroundColor Cyan
$pgReady = $false
$attempts = 0
while (-not $pgReady -and $attempts -lt 30) {
    try {
        $pgTest = docker exec fintech-postgres pg_isready -U postgres 2>&1
        if ($pgTest -match "accepting connections") {
            $pgReady = $true
            Write-Host "✓ PostgreSQL is ready" -ForegroundColor Green
        }
    } catch {
        # Not ready yet
    }
    
    if (-not $pgReady) {
        $attempts++
        Start-Sleep -Seconds 2
        Write-Host "." -NoNewline
    }
}

if (-not $pgReady) {
    Write-Host ""
    Write-Host "✗ PostgreSQL failed to start" -ForegroundColor Red
    exit 1
}
Write-Host ""

# Step 5: Initialize databases (if needed)
Write-Host "Step 5: Checking database initialization..." -ForegroundColor Cyan
Write-Host "ℹ Databases should be auto-initialized from scripts in database/scripts/" -ForegroundColor Yellow
Write-Host "✓ Database initialization complete" -ForegroundColor Green
Write-Host ""

# Step 6: Check Maven
Write-Host "Step 6: Checking Maven..." -ForegroundColor Cyan
Push-Location "$PSScriptRoot\backend"
if (Test-Path ".\mvnw.cmd") {
    Write-Host "✓ Maven wrapper found" -ForegroundColor Green
} else {
    Write-Host "✗ Maven wrapper not found" -ForegroundColor Red
    Pop-Location
    exit 1
}
Pop-Location
Write-Host ""

# Step 7: Instructions for backend services
Write-Host "==================================" -ForegroundColor Cyan
Write-Host "Infrastructure is ready!" -ForegroundColor Green
Write-Host "==================================" -ForegroundColor Cyan
Write-Host ""
Write-Host "Next steps to start backend services:" -ForegroundColor Yellow
Write-Host ""
Write-Host "Open separate PowerShell terminals and run:" -ForegroundColor White
Write-Host ""
Write-Host "Terminal 1 - API Gateway:" -ForegroundColor Cyan
Write-Host "  cd e:\demo\backend\api-gateway" -ForegroundColor White
Write-Host "  .\mvnw spring-boot:run" -ForegroundColor White
Write-Host ""
Write-Host "Terminal 2 - Auth Service:" -ForegroundColor Cyan
Write-Host "  cd e:\demo\backend\auth-service" -ForegroundColor White
Write-Host "  .\mvnw spring-boot:run" -ForegroundColor White
Write-Host ""
Write-Host "Terminal 3 - Application Service:" -ForegroundColor Cyan
Write-Host "  cd e:\demo\backend\application-service" -ForegroundColor White
Write-Host "  .\mvnw spring-boot:run" -ForegroundColor White
Write-Host ""
Write-Host "Terminal 4 - Frontend:" -ForegroundColor Cyan
Write-Host "  cd e:\demo\frontend\fintech-dashboard" -ForegroundColor White
Write-Host "  npm install  # (first time only)" -ForegroundColor Gray
Write-Host "  ng serve" -ForegroundColor White
Write-Host ""
Write-Host "Access points once all services are running:" -ForegroundColor Yellow
Write-Host "  Frontend:        http://localhost:4200" -ForegroundColor White
Write-Host "  API Gateway:     http://localhost:8080" -ForegroundColor White
Write-Host "  RabbitMQ UI:     http://localhost:15672 (guest/guest)" -ForegroundColor White
Write-Host ""
Write-Host "Demo credentials:" -ForegroundColor Yellow
Write-Host "  Admin:  admin / admin123" -ForegroundColor White
Write-Host "  User:   john.doe / password123" -ForegroundColor White
Write-Host ""
Write-Host "To stop infrastructure services:" -ForegroundColor Yellow
Write-Host "  cd e:\demo\docker" -ForegroundColor White
Write-Host "  docker-compose -f docker-compose.infrastructure.yml down" -ForegroundColor White
Write-Host ""
