# Fintech Microservices Application

A full-stack fintech application with microservices architecture, dynamic form builder, and multi-page application workflows.

## 🚀 Quick Start

### Prerequisites

- **Docker Desktop** (with Docker Compose)
- **Node.js** 18+ (for local frontend development)
- **Java 17+** & **Maven** (for local backend development)
- **Git**

### One-Command Startup

```powershell
# Start entire application
docker-compose -f docker/docker-compose.yml up -d

# Access the application
# Frontend: http://localhost:4200
# API Gateway: http://localhost:8080
```

### Default Credentials

- **SuperAdmin**: `admin@fintech.com` / `password`

---

## 📋 Architecture

### Microservices

| Service | Port | Description |
|---------|------|-------------|
| **Frontend** | 4200 | Angular 17 + Material UI + Formly |
| **API Gateway** | 8080 | Spring Cloud Gateway with JWT auth |
| **Auth Service** | 8081 | User authentication & authorization |
| **Application Service** | 8086 | Loan & credit card applications |
| **Form Config Service** | 8087 | Dynamic form builder with admin APIs |
| **PostgreSQL** | 5432 | Primary database (3 databases) |
| **Redis** | 6379 | Caching & rate limiting |
| **RabbitMQ** | 5672, 15672 | Message broker |

### Technology Stack

**Backend:**
- Spring Boot 3.2.0
- Spring Cloud Gateway
- Spring Security + JWT
- Spring Data JPA
- PostgreSQL 14
- Redis 7
- RabbitMQ 3
- Docker & Docker Compose

**Frontend:**
- Angular 17 (Standalone Components)
- Angular Material
- @ngx-formly/material (Dynamic Forms)
- NgRx (State Management)
- RxJS

---

## 🛠️ Development Setup

### Backend Services

Each service can be run independently:

```powershell
# Auth Service
cd backend/auth-service
mvn clean install
mvn spring-boot:run

# Application Service
cd backend/application-service
mvn clean install
mvn spring-boot:run

# Form Config Service
cd backend/form-config-service
mvn clean install
mvn spring-boot:run

# API Gateway
cd backend/api-gateway
mvn clean install
mvn spring-boot:run
```

### Frontend Development

```powershell
cd frontend/fintech-dashboard
npm install
ng serve

# Access at http://localhost:4200
# Auto-proxies API calls to http://localhost:8080
```

### Database Access

```powershell
# Connect to PostgreSQL
docker exec -it fintech-postgres psql -U postgres -d auth_db

# Available databases:
# - auth_db (users, roles)
# - application_db (loan applications)
# - formconfig_db (dynamic forms)
```

---

## 🎯 Key Features

### 1. Dynamic Form Builder (SuperAdmin)

- **Visual Form Creation**: Drag-and-drop form builder
- **Multi-Page Forms**: Complex workflows with progress tracking
- **Conditional Logic**: Show/hide fields based on rules
- **Version Control**: Form versioning with rollback capability
- **Admin APIs**: 35+ REST endpoints for form management

**Access**: Login as SuperAdmin → Admin Dashboard → Form Builder

**API Documentation**: http://localhost:8087/swagger-ui.html

### 2. Multi-Page Application Forms

Pre-configured forms:
- **Account Opening** (4 pages)
- **Personal Loan** (5 pages)
- **Credit Card Application** (5 pages)

All forms use Formly for dynamic rendering and support:
- Progress tracking
- Save & resume
- Field validation
- Conditional fields

### 3. Authentication & Authorization

- **Roles**: SUPERADMIN, ADMIN, MANAGER, USER
- **JWT Tokens**: Access + Refresh tokens
- **BCrypt Password Hashing**
- **Role-based routing** in frontend

### 4. User Management

- **Create SuperAdmin UI**: `/admin/create-superadmin`
- **Self-registration**: `/register`
- **User profiles** with roles

---

## 📁 Project Structure

```
fintech-microservices-app/
├── backend/
│   ├── api-gateway/           # Spring Cloud Gateway
│   ├── auth-service/          # Authentication & JWT
│   ├── application-service/   # Loan applications
│   └── form-config-service/   # Dynamic form builder
├── frontend/
│   └── fintech-dashboard/     # Angular 17 SPA
├── database/
│   └── scripts/               # SQL initialization scripts
├── docker/
│   ├── docker-compose.yml     # All services
│   └── docker-compose.infrastructure.yml  # DB + Redis + RabbitMQ only
└── README.md
```

---

## 🔧 Configuration

### Environment Variables

Edit `docker/docker-compose.yml` or create `.env` files:

```yaml
# PostgreSQL
POSTGRES_USER=postgres
POSTGRES_PASSWORD=fintech123

# JWT
JWT_SECRET=your-secret-key-here
JWT_EXPIRATION=3600000

# Redis
REDIS_HOST=redis
REDIS_PORT=6379

# RabbitMQ
RABBITMQ_HOST=rabbitmq
RABBITMQ_PORT=5672
```

### API Gateway Routes

Routes configured in `backend/api-gateway/src/main/resources/application-docker.yml`:

- `/api/auth/**` → Auth Service (8081)
- `/api/applications/**` → Application Service (8086)
- `/api/form-config/**` → Form Config Service (8087)

---

## 🧪 Testing

### Test User Creation

```powershell
# Login as admin
# Navigate to: http://localhost:4200/admin/create-superadmin

# Or use the registration API:
curl -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "username": "testuser",
    "email": "test@example.com",
    "password": "Password123!",
    "firstName": "Test",
    "lastName": "User",
    "role": "USER"
  }'
```

### Testing Multi-Page Forms

1. Login at http://localhost:4200/login
2. Navigate to Applications → Account Opening
3. Fill out the 4-page form with progress tracking
4. Submit and view in Applications list

### Testing Form Builder

1. Login as SuperAdmin
2. Go to Admin Dashboard → Form Builder
3. View existing forms (Account Opening, Personal Loan, Credit Card)
4. Click Edit to modify or Clone to create new forms

---

## 📚 API Documentation

### Swagger UI Endpoints

- **Auth Service**: http://localhost:8081/swagger-ui.html
- **Application Service**: http://localhost:8086/swagger-ui.html
- **Form Config Service**: http://localhost:8087/swagger-ui.html

### Form Builder Admin API

Comprehensive guide: `backend/form-config-service/ADMIN_API_GUIDE.md`

**Key Endpoints:**

```bash
# List all forms
GET /api/admin/forms

# Create new form
POST /api/admin/forms
{
  "formType": "LOAN_APPLICATION",
  "formName": "Personal Loan Form",
  "isMultiPage": true
}

# Add page to form
POST /api/admin/forms/{formId}/pages

# Add field to page
POST /api/admin/pages/{pageId}/fields

# Publish form
POST /api/admin/forms/{formId}/publish
```

---

## 🐛 Troubleshooting

### Services Not Starting

```powershell
# Check container status
docker ps -a

# View logs
docker logs auth-service
docker logs form-config-service
docker logs fintech-frontend

# Restart all services
docker-compose -f docker/docker-compose.yml restart
```

### Database Connection Issues

```powershell
# Check if PostgreSQL is running
docker ps | findstr postgres

# Verify database exists
docker exec -it fintech-postgres psql -U postgres -c "\l"

# Re-initialize databases
docker-compose down -v
docker-compose up -d
```

### Frontend Build Errors

```powershell
cd frontend/fintech-dashboard

# Clear cache and reinstall
Remove-Item -Recurse -Force node_modules, .angular
npm install

# Rebuild
npm run build
```

### Port Conflicts

If ports are already in use:

```powershell
# Find process using port
netstat -ano | findstr :8080

# Kill process
taskkill /PID <pid> /F
```

---

## 🚀 Deployment

### Production Build

```powershell
# Build all services
docker-compose -f docker/docker-compose.yml build

# Start in production mode
docker-compose -f docker/docker-compose.yml up -d
```

### Environment-Specific Configs

- Development: `application.yml`
- Docker: `application-docker.yml`
- Production: Create `application-prod.yml`

---

## 🔐 Security Considerations

### Before Production:

1. **Change default passwords** in `docker-compose.yml`
2. **Update JWT secret** to a strong random value
3. **Enable HTTPS** for all services
4. **Configure CORS** to allow only trusted origins
5. **Set up rate limiting** in API Gateway
6. **Enable audit logging** in Form Config Service
7. **Implement proper backup** strategy for PostgreSQL

---

## 📝 Common Tasks

### Adding a New Microservice

1. Create Spring Boot project in `backend/`
2. Add Dockerfile
3. Register in `docker-compose.yml`
4. Add route in API Gateway configuration
5. Initialize database schema in `database/scripts/`

### Creating a New Form

1. Login as SuperAdmin
2. Navigate to Form Builder
3. Click "Create New Form"
4. Add pages and fields
5. Configure routing and conditional logic
6. Publish form
7. Form becomes available at `/applications/{form-type}`

### Adding a New Role

1. Add to `database/scripts/02-auth-schema.sql`:
   ```sql
   INSERT INTO roles (name, description) VALUES ('NEW_ROLE', 'Description');
   ```
2. Update `Role.java` entity
3. Add to frontend `RoleName` enum
4. Configure access in `role.guard.ts`

---

## 🤝 Contributing

### Development Workflow

1. Create feature branch: `git checkout -b feature/your-feature`
2. Make changes and test locally
3. Run tests: `mvn test` (backend) or `ng test` (frontend)
4. Commit with descriptive message
5. Push and create Pull Request

### Code Style

- **Backend**: Follow Spring Boot best practices
- **Frontend**: Use Angular style guide
- **Commits**: Use conventional commits format

---

## 📞 Support & Resources

### Documentation

- **Form Builder Guide**: `backend/form-config-service/ADMIN_API_GUIDE.md`
- **Formly Guide**: `frontend/fintech-dashboard/FORMLY_NGRX_GUIDE.md`
- **Docker Compose**: `docker/docker-compose.yml`

### Useful Commands

```powershell
# View all running containers
docker ps

# Stop all services
docker-compose -f docker/docker-compose.yml down

# Remove volumes (clean slate)
docker-compose -f docker/docker-compose.yml down -v

# View logs for specific service
docker logs -f auth-service

# Rebuild single service
docker-compose -f docker/docker-compose.yml build form-config-service
docker-compose -f docker/docker-compose.yml up -d form-config-service
```

---

## 📊 Database Schema

### Auth Database (auth_db)

- `users` - User accounts
- `roles` - Role definitions (SUPERADMIN, ADMIN, MANAGER, USER)

### Application Database (application_db)

- `account_applications` - Bank account applications
- `personal_loan_applications` - Personal loan applications
- `credit_card_applications` - Credit card applications
- `vehicle_loan_applications` - Vehicle loan applications
- `home_equity_applications` - Home equity applications

### Form Config Database (formconfig_db)

- `form_definitions` - Form metadata
- `form_pages` - Multi-page structure
- `form_fields` - Field configurations
- `form_routes` - Navigation logic
- `conditional_rules` - Field visibility rules
- `form_versions` - Version history
- `form_audit_log` - Change tracking

---

## 🎓 Learning Resources

### Spring Boot Microservices
- [Spring Cloud Gateway](https://spring.io/projects/spring-cloud-gateway)
- [Spring Security](https://spring.io/projects/spring-security)
- [Spring Data JPA](https://spring.io/projects/spring-data-jpa)

### Angular Development
- [Angular Documentation](https://angular.io/docs)
- [Angular Material](https://material.angular.io/)
- [Formly Forms](https://formly.dev/)
- [NgRx State Management](https://ngrx.io/)

### Docker & Containerization
- [Docker Compose](https://docs.docker.com/compose/)
- [Docker Best Practices](https://docs.docker.com/develop/dev-best-practices/)

---

## 📜 License

MIT License - See LICENSE file for details

---

## 👥 Authors

- **snjsinghdev** - Initial work - [GitHub](https://github.com/snjsinghdev)

---

**Happy Coding! 🚀**
