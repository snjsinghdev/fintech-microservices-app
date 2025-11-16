Write-Host "========================================" -ForegroundColor Cyan
Write-Host "FinTech Backend Services Startup Guide" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""
Write-Host "Infrastructure Status:" -ForegroundColor Green
docker ps --format "table {{.Names}}\t{{.Status}}\t{{.Ports}}" | Select-String fintech
Write-Host ""
Write-Host "========================================" -ForegroundColor Cyan
Write-Host "Open 3 PowerShell windows and run:" -ForegroundColor Yellow
Write-Host ""
Write-Host "Window 1 - API Gateway (Port 8080):" -ForegroundColor Cyan
Write-Host "  cd e:\demo\backend\api-gateway" -ForegroundColor White
Write-Host "  .\mvnw spring-boot:run" -ForegroundColor White
Write-Host ""
Write-Host "Window 2 - Auth Service (Port 8081):" -ForegroundColor Cyan
Write-Host "  cd e:\demo\backend\auth-service" -ForegroundColor White
Write-Host "  .\mvnw spring-boot:run" -ForegroundColor White
Write-Host ""
Write-Host "Window 3 - Application Service (Port 8085):" -ForegroundColor Cyan
Write-Host "  cd e:\demo\backend\application-service" -ForegroundColor White
Write-Host "  .\mvnw spring-boot:run" -ForegroundColor White
Write-Host ""
Write-Host "Wait ~2-3 minutes per service to start" -ForegroundColor Yellow
Write-Host ""
Write-Host "When all services are running, start frontend:" -ForegroundColor Cyan
Write-Host "  cd e:\demo\frontend\fintech-dashboard" -ForegroundColor White
Write-Host "  npm install  # (first time only)" -ForegroundColor Gray
Write-Host "  ng serve" -ForegroundColor White
Write-Host ""
Write-Host "Access application at: http://localhost:4200" -ForegroundColor Green
Write-Host "RabbitMQ UI at: http://localhost:15672 (guest/guest)" -ForegroundColor Green
Write-Host ""
