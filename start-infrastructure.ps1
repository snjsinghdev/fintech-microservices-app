# Quick Start Script - Starts infrastructure only
# Use this to start PostgreSQL, Redis, and RabbitMQ

Write-Host "Starting FinTech Infrastructure..." -ForegroundColor Cyan

# Check Docker
docker ps 2>&1 | Out-Null
if (-not $?) {
    Write-Host "Error: Docker is not running. Please start Docker Desktop." -ForegroundColor Red
    exit 1
}

# Create network if it doesn't exist
$networkExists = docker network ls --filter name=fintech-network -q
if (-not $networkExists) {
    Write-Host "Creating network..." -ForegroundColor Yellow
    docker network create fintech-network
}

# Start infrastructure
cd "$PSScriptRoot\docker"
docker-compose -f docker-compose.infrastructure.yml up -d

Write-Host ""
Write-Host "Infrastructure started!" -ForegroundColor Green
Write-Host ""
Write-Host "Services:" -ForegroundColor Cyan
Write-Host "  PostgreSQL:  localhost:5432" -ForegroundColor White
Write-Host "  Redis:       localhost:6379" -ForegroundColor White
Write-Host "  RabbitMQ:    localhost:5672" -ForegroundColor White
Write-Host "  RabbitMQ UI: http://localhost:15672 (guest/guest)" -ForegroundColor White
