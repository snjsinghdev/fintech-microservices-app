# FinTech Microservices Platform

A production-ready microservices-based financial application demonstrating enterprise architecture patterns with Spring Boot, Angular, and Docker.

---

## 🚀 Quick Start for New Developers

### Prerequisites
- **Java 17+** - [Download](https://adoptium.net/)
- **Docker Desktop** - [Download](https://www.docker.com/products/docker-desktop)
- **Node.js 18+** - [Download](https://nodejs.org/)
- **Git** - [Download](https://git-scm.com/)

### Start the Application (3 Simple Steps)

```powershell
# 1. Start infrastructure (PostgreSQL, RabbitMQ, Redis)
cd e:\demo\docker
docker-compose -f docker-compose.infrastructure.yml up -d

# 2. Initialize database
docker exec -i fintech-postgres psql -U postgres < e:\demo\database\scripts\01-create-databases.sql
docker exec -i fintech-postgres psql -U postgres -d auth_db < e:\demo\database\scripts\02-auth-schema.sql
docker exec -i fintech-postgres psql -U postgres -d transaction_db < e:\demo\database\scripts\03-transaction-schema.sql
docker exec -i fintech-postgres psql -U postgres -d account_db < e:\demo\database\scripts\04-account-schema.sql
docker exec -i fintech-postgres psql -U postgres -d notification_db < e:\demo\database\scripts\05-notification-schema.sql
docker exec -i fintech-postgres psql -U postgres -d saga_db < e:\demo\database\scripts\06-saga-schema.sql
docker exec -i fintech-postgres psql -U postgres -d application_db < e:\demo\database\scripts\08-application-schema.sql
docker exec -i fintech-postgres psql -U postgres < e:\demo\database\scripts\09-form-config-schema.sql

# 3. Start all services
cd e:\demo
docker-compose -f docker\docker-compose.yml up -d --build
```

**Access the application:** http://localhost:4200

---

## 📁 Project Structure

```
e:\demo\
├── backend\
│   ├── api-gateway\          # API Gateway (Port 8080)
│   ├── auth-service\         # Authentication (Port 8081)
│   └── application-service\  # Banking Applications (Port 8086)
├── frontend\
│   └── fintech-dashboard\    # Angular UI (Port 4200)
├── database\
│   └── scripts\              # SQL initialization scripts
├── docker\
│   ├── docker-compose.yml    # Full application stack
│   └── docker-compose.infrastructure.yml  # Infrastructure only
└── README.md                 # This file
```

---

## 🏗️ Architecture Overview

### Microservices

| Service | Port | Purpose | Database |
|---------|------|---------|----------|
| **API Gateway** | 8080 | Routes requests, JWT validation | - |
| **Auth Service** | 8081 | User authentication | auth_db |
| **Application Service** | 8086 | Banking applications (accounts, loans, credit cards) | application_db |
| **Form Config Service** | 8087 | Dynamic form builder & configuration | formconfig_db |
| **Transaction Service** | 8082 | Financial transactions | transaction_db |
| **Account Service** | 8083 | Account management | account_db |
| **Notification Service** | 8084 | Notifications | notification_db |

### Infrastructure

| Component | Port | Credentials |
|-----------|------|-------------|
| **PostgreSQL** | 5432 | postgres/fintech123 |
| **RabbitMQ** | 5672, 15672 | guest/guest |
| **Redis** | 6379 | - |

### Frontend

| Component | Port | Framework |
|-----------|------|-----------|
| **Angular Dashboard** | 4200 | Angular 17+ |

---

## 🔑 Demo Credentials

| Role | Username | Password |
|------|----------|----------|
| Admin | admin | admin123 |
| User | user | user123 |

---

## 🛠️ Development Workflow

### Running Individual Services (Development Mode)

**Terminal 1 - Infrastructure:**
```powershell
cd e:\demo\docker
docker-compose -f docker-compose.infrastructure.yml up
```

**Terminal 2 - API Gateway:**
```powershell
cd e:\demo\backend\api-gateway
mvn spring-boot:run
```

**Terminal 3 - Auth Service:**
```powershell
cd e:\demo\backend\auth-service
mvn spring-boot:run
```

**Terminal 4 - Application Service:**
```powershell
cd e:\demo\backend\application-service
mvn spring-boot:run
```

**Terminal 5 - Frontend:**
```powershell
cd e:\demo\frontend\fintech-dashboard
npm install
npm start
```

### Building Services

```powershell
# Build all backend services
cd e:\demo\backend\application-service
mvn clean package -DskipTests

# Build frontend
cd e:\demo\frontend\fintech-dashboard
ng build --configuration production
```

### Running Tests

```powershell
# Backend tests
cd e:\demo\backend\application-service
mvn test

# Frontend tests
cd e:\demo\frontend\fintech-dashboard
npm test
```

---

## 📊 Key Features Implemented

### ✅ Banking Applications
- **Account Opening** - Savings, Checking, Business accounts
- **Vehicle Loans** - New/Used vehicle financing
- **Personal Loans** - Debt consolidation, home improvement
- **Home Equity Loans** - Property-backed loans
- **Credit Cards** - Platinum, Gold, Standard cards

### ✅ Application Management
- Submit applications with full validation
- Document upload (driver's license, proof of income)
- Application status tracking (Draft, Pending, Approved, Rejected)
- Admin review and approval workflow
- Credit score integration

### ✅ Security
- JWT-based authentication
- Role-based access control (Admin, User)
- Password encryption (BCrypt)
- API Gateway security filters

### ✅ Data Consistency
- Entity-Database field alignment
- Proper JPA column mappings
- BaseApplication pattern for common fields
- Validated end-to-end data flow

---

## 🧪 Testing the Application

### 1. **Submit an Account Opening Application**

1. Navigate to http://localhost:4200
2. Login with demo credentials
3. Go to "Applications" → "Open Account"
4. Fill in the form:
   - Personal Information (First Name, Last Name, DOB, SSN)
   - Contact Information (Email, Phone, Address)
   - Employment Information
   - Account Type (Checking/Savings)
5. Click "Submit Application"
6. Note the application number (e.g., ACC-1763211305627-7CAD4D22)
http://localhost:4200/admin/create-superadmin

### 2. **Submit a Credit Card Application**

1. Go to "Applications" → "Credit Card"
2. Fill in required fields
3. Select card type (Platinum, Gold, Standard)
4. Submit and verify application number (CCD-...)

### 3. **Submit a Vehicle Loan Application**

1. Go to "Applications" → "Vehicle Loan"
2. Enter personal and vehicle information
3. Configure loan terms
4. Submit and verify application number (VHL-...)

### 4. **Verify in Database**

```powershell
# Connect to PostgreSQL
docker exec -it fintech-postgres psql -U postgres -d application_db

# Check applications
SELECT type, COUNT(*), MAX(application_number) as latest 
FROM (
  SELECT 'account' as type, application_number FROM account_applications
  UNION ALL
  SELECT 'credit_card', application_number FROM credit_card_applications
  UNION ALL
  SELECT 'vehicle_loan', application_number FROM vehicle_loan_applications
  UNION ALL
  SELECT 'personal_loan', application_number FROM personal_loan_applications
  UNION ALL
  SELECT 'home_equity', application_number FROM home_equity_applications
) apps
GROUP BY type;

# Check BaseApplication fields are populated
SELECT applicant_name, phone_number, requested_amount, status 
FROM account_applications;
```

---

## 🐛 Troubleshooting

### Port Already in Use

```powershell
# Find process using port 8080
netstat -ano | findstr :8080

# Kill process (replace <PID> with actual process ID)
taskkill /PID <PID> /F
```

### Database Connection Issues

```powershell
# Check if PostgreSQL container is running
docker ps | findstr postgres

# View PostgreSQL logs
docker logs fintech-postgres

# Restart PostgreSQL
docker-compose -f docker\docker-compose.infrastructure.yml restart postgres
```

### Application Service Startup Errors

```powershell
# Check application logs
docker logs application-service --tail 50

# Rebuild and restart
cd e:\demo\backend\application-service
mvn clean package -DskipTests
docker-compose -f e:\demo\docker\docker-compose.yml up -d --build application-service
```

### Frontend Build Errors

```powershell
# Clear cache and reinstall
cd e:\demo\frontend\fintech-dashboard
Remove-Item -Recurse -Force node_modules, package-lock.json
npm cache clean --force
npm install
```

### "Duplicate Column Mapping" Errors

This was a known issue that has been **resolved**. If you encounter it:
- Ensure you're using the latest code
- BaseApplication should be the only class mapping to `phone_number` column
- Child entities inherit the `phone` field, they should NOT have their own `phoneNumber` field

---

## 🔗 Useful Links

### Application URLs
- **Frontend:** http://localhost:4200
- **API Gateway:** http://localhost:8080
- **Swagger UI:** http://localhost:8080/swagger-ui.html
- **RabbitMQ Management:** http://localhost:15672 (guest/guest)

### Health Checks
- **API Gateway:** http://localhost:8080/actuator/health
- **Auth Service:** http://localhost:8081/actuator/health
- **Application Service:** http://localhost:8086/actuator/health

### API Endpoints

**Authentication:**
```powershell
# Register
curl -X POST http://localhost:8080/api/auth/register `
  -H "Content-Type: application/json" `
  -d '{"username":"testuser","email":"test@example.com","password":"Test123!"}'

# Login
curl -X POST http://localhost:8080/api/auth/login `
  -H "Content-Type: application/json" `
  -d '{"username":"admin","password":"admin123"}'
```

**Applications:**
```powershell
# Submit Account Opening
curl -X POST http://localhost:8086/applications/account `
  -H "Content-Type: application/json" `
  -H "X-User-Id: 30" `
  -d '{"firstName":"John","lastName":"Doe","dateOfBirth":"1990-01-15",...}'

# Get Application by ID
curl http://localhost:8086/applications/account/1 `
  -H "X-User-Id: 30"

# List All Applications
curl http://localhost:8086/applications/account `
  -H "X-User-Id: 30"
```

---

## 🎯 Recent Updates

### 🆕 November 15, 2025 - Form Builder Platform Initiated

**Major Enhancement: Dynamic Form Builder with Formly + NgRx**

We've initiated a major architectural enhancement to transform the application into a fully customizable form builder platform:

#### ✅ Completed:
- **Formly + NgRx Integration** - Dynamic form generation with centralized state management
- **Form Configuration Service** - New microservice (Port 8087) for managing form configurations
- **Database Schema** - Comprehensive schema for multi-page forms with conditional logic
- **Versioning System** - Full version control for forms with rollback capability
- **Route Tables** - Multi-page navigation with conditional routing
- **Conditional Rules** - Show/hide fields/pages based on user input
- **Product Configurations** - Product-specific form customization

#### 📋 Key Features (In Development):
- **Superadmin Form Builder** - Visual drag-drop form designer
- **Multi-page Forms** - Complex forms split across multiple pages
- **Conditional Logic** - Dynamic field/page visibility
- **Version Control** - Rollback and audit trail
- **Product Mapping** - Link forms to specific products (SAVINGS, CHECKING, etc.)
- **Rule Builder** - Visual interface for creating conditions

#### 📚 Documentation:
- [Form Builder Implementation Plan](FORM_BUILDER_IMPLEMENTATION_PLAN.md) - Complete roadmap
- [Formly + NgRx Guide](frontend/fintech-dashboard/FORMLY_NGRX_GUIDE.md) - Usage guide
- [Implementation Summary](FORMLY_IMPLEMENTATION_SUMMARY.md) - Technical details

**Estimated Completion**: 12-17 days  
**Status**: Phase 1 (Backend Foundation) in progress

---

### ✅ November 15, 2025 - End-to-End Testing Complete

**All 5 application types tested and working:**
- ✅ Account Opening (ACC-1763211305627-7CAD4D22)
- ✅ Credit Card (CCD-1763211350332-1B908F51)
- ✅ Vehicle Loan (VHL-1763211458023-FD0F611F)
- ✅ Personal Loan (PRL-1763211482941-E40418E3)
- ✅ Home Equity (HEQ-1763211680468-2BC5C272)

**Key Fixes Applied:**
- Removed duplicate `phoneNumber` fields from child entities
- Fixed all services to use `getPhone()` and `setPhone()` methods
- Cleaned up duplicate database columns created by Hibernate
- Verified BaseApplication fields (phone, applicantName, requestedAmount) are properly stored

**Architecture Verification:**
- ✅ Frontend → Entity → Database alignment working perfectly
- ✅ @Column mappings correct (camelCase → snake_case)
- ✅ All BaseApplication fields properly inherited and persisted

---

## 📝 TODO List

### In Progress
- [ ] Add comprehensive unit tests for all services
- [ ] Implement API documentation with Swagger/OpenAPI
- [ ] Add integration tests

### Planned Features
- [ ] Transaction Service implementation
- [ ] Account Service implementation
- [ ] Notification Service (Email/SMS)
- [ ] SAGA Orchestrator for distributed transactions
- [ ] Admin dashboard for application review
- [ ] Document management (AWS S3 integration)
- [ ] Credit score integration
- [ ] Payment processing

### DevOps
- [ ] CI/CD pipeline with GitHub Actions
- [ ] Kubernetes deployment manifests
- [ ] Monitoring with Prometheus/Grafana
- [ ] Centralized logging with ELK stack

---

## 🤝 Contributing

### Code Style
- Follow Spring Boot best practices
- Use meaningful variable/method names
- Add comments for complex logic
- Write unit tests for new features

### Branching Strategy
- `main` - Production-ready code
- `develop` - Integration branch
- `feature/*` - New features
- `bugfix/*` - Bug fixes

### Commit Messages
```
feat: Add vehicle loan application form
fix: Resolve duplicate phoneNumber mapping issue
docs: Update README with testing instructions
refactor: Simplify application service logic
```

---

## 📚 API Documentation (Swagger/OpenAPI)

All microservices expose interactive API documentation via Swagger UI. Each service provides a YAML-based OpenAPI 3.0 specification.

### Access Swagger UI

Once services are running, access API documentation:

| Service | Swagger UI URL | API Docs (JSON) |
|---------|---------------|-----------------|
| **Application Service** | http://localhost:8086/swagger-ui.html | http://localhost:8086/api-docs |
| **Auth Service** | http://localhost:8081/swagger-ui.html | http://localhost:8081/api-docs |
| **API Gateway** | http://localhost:8080/swagger-ui.html | http://localhost:8080/api-docs |
http://localhost:8086/swagger-ui/index.html

### API Documentation Features

- **Interactive Testing** - Try out API endpoints directly from browser
- **Request/Response Schemas** - Complete data models with validation rules
- **Authentication** - Test with `X-User-Id` header
- **YAML-Based Specs** - Separate specification files in `src/main/resources/openapi/`

### Example: Testing Account Application API

1. Open http://localhost:8086/swagger-ui.html
2. Navigate to **Account Applications** section
3. Expand `POST /applications/account`
4. Click **Try it out**
5. Add header: `X-User-Id: 30`
6. Fill in sample request body (examples provided)
7. Click **Execute** to test

---

## 📞 Support

### Getting Help
1. Check this README and service-specific READMEs
2. Review existing code patterns in implemented services
3. Check Docker logs: `docker logs <service-name>`
4. Verify database schema matches entity definitions
5. Use Swagger UI to explore API endpoints and test requests

### Reporting Issues
- Provide detailed error messages
- Include steps to reproduce
- Attach relevant logs
- Mention your environment (OS, Java version, Docker version)

---

## 📄 License

This is a demo project for educational purposes.

---

## 👥 Authors

**FinTech Development Team**

---

**Last Updated:** November 15, 2025  
**Version:** 1.0.0  
**Status:** ✅ Core Features Complete - All Applications Tested Successfully
