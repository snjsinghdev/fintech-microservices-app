# FinTech Microservices Platform - AI Agent Creation Prompt

## Project Overview
Create a production-ready microservices-based financial application platform with Spring Boot backend, Angular frontend, and Docker containerization. The system handles banking applications (account opening, credit cards, loans) with a complete microservices architecture.

---

## Tech Stack Requirements

### Backend
- **Java 17** with Spring Boot 3.2.0
- **Spring Data JPA** with Hibernate
- **PostgreSQL** databases (separate DB per service)
- **RabbitMQ** for async messaging
- **Spring AMQP** for message handling
- **SpringDoc OpenAPI 3** (YAML-based specifications)
- **Lombok** for boilerplate reduction
- **Spring Validation** with Jakarta Bean Validation
- **AWS S3 SDK** for document storage
- **Docker** multi-stage builds

### Frontend
- **Angular 17+** with standalone components
- **TypeScript** with strict mode
- **RxJS** for reactive programming
- **Angular Material** or Bootstrap for UI
- **Reactive Forms** with validation
- **HttpClient** with interceptors
- **Guards** for route protection

### Infrastructure
- **Docker Compose** for orchestration
- **PostgreSQL 15** with multiple databases
- **RabbitMQ 3** with management plugin
- **Nginx** as reverse proxy for frontend

---

## Architecture Design

### Microservices Structure

```
backend/
├── api-gateway/          # Port 8080 - Entry point, routing
├── auth-service/         # Port 8081 - Authentication, JWT
├── application-service/  # Port 8086 - Banking applications (MAIN SERVICE)
├── transaction-service/  # Port 8082 - Transaction processing
├── account-service/      # Port 8083 - Account management
└── notification-service/ # Port 8084 - Email/SMS notifications
```

### Database-Per-Service Pattern

Each service has its own PostgreSQL database:
- `auth_db` - User credentials, roles, sessions
- `application_db` - Banking applications (5 types)
- `transaction_db` - Financial transactions
- `account_db` - Account details, balances
- `notification_db` - Notification logs
- `saga_db` - Distributed transaction coordination

---

## Core Service Implementation: Application Service

### 1. Domain Model (5 Application Types)

#### Account Opening Application
```java
@Entity
@Table(name = "account_applications")
@Data @NoArgsConstructor @AllArgsConstructor
public class AccountApplication {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    private Long userId;
    private String applicationNumber; // Pattern: ACC-{timestamp}-{random}
    
    @Enumerated(EnumType.STRING)
    private ApplicationStatus status; // DRAFT, PENDING, APPROVED, REJECTED
    
    // Personal Information
    private String firstName;
    private String lastName;
    private String middleName;
    private LocalDate dateOfBirth;
    private String ssn;
    private String email;
    private String phoneNumber;
    
    // Address Information
    private String streetAddress;
    private String city;
    private String state;
    private String zipCode;
    private String country;
    private String residenceType;
    private Integer yearsAtAddress;
    private Integer monthsAtAddress;
    
    // Employment Information
    private String employmentStatus;
    private String employer;
    private String occupation;
    private Integer yearsEmployed;
    private Integer monthsEmployed;
    private Double annualIncome;
    
    // Account Specific
    @Enumerated(EnumType.STRING)
    private AccountType accountType; // CHECKING, SAVINGS, BUSINESS
    private Double initialDeposit;
    private String purposeOfAccount;
    
    // Timestamps
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private LocalDateTime submittedAt;
    private LocalDateTime reviewedAt;
    private LocalDateTime approvedAt;
    
    // Review Information
    private String reviewNotes;
    private String rejectionReason;
    private String reviewedBy;
}
```

#### Credit Card Application
```java
@Entity
@Table(name = "credit_card_applications")
@Data @NoArgsConstructor @AllArgsConstructor
public class CreditCardApplication {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    private Long userId;
    private String applicationNumber; // Pattern: CC-{timestamp}-{random}
    
    @Enumerated(EnumType.STRING)
    private ApplicationStatus status;
    
    // Personal + Address (same as above)
    // ... all personal fields ...
    
    // Financial Information
    private Double annualIncome;
    private Integer creditScore;
    private Double monthlyHousingPayment;
    private Double otherMonthlyDebtPayments;
    private Boolean hasBankruptcy;
    private Boolean hasForeclosure;
    
    // Card Specific
    @Enumerated(EnumType.STRING)
    private CardType cardType; // PLATINUM, GOLD, STANDARD
    private Double requestedCreditLimit;
    private Boolean hasBalanceTransfer;
    private Double balanceTransferAmount;
    private Boolean hasAuthorizedUsers;
    private Integer numberOfAuthorizedUsers;
    
    // Additional Debt Info
    private Double otherCreditCardDebt;
    private Double totalMonthlyDebtPayments;
    
    // Timestamps and Review (same pattern)
}
```

#### Vehicle Loan Application
```java
@Entity
@Table(name = "vehicle_loan_applications")
@Data @NoArgsConstructor @AllArgsConstructor
public class VehicleLoanApplication {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    private Long userId;
    private String applicationNumber; // Pattern: VL-{timestamp}-{random}
    
    // Personal fields...
    
    // Vehicle Information
    @Enumerated(EnumType.STRING)
    private VehicleType vehicleType; // NEW, USED
    private Integer vehicleYear;
    private String vehicleMake;
    private String vehicleModel;
    private String vehicleVIN;
    private Double vehiclePrice;
    
    // Loan Details
    private Double downPayment;
    private Double loanAmount;
    private Integer termMonths; // 12-84 months
    
    // Financial Info
    private Double annualIncome;
    private String employmentStatus;
    
    // Timestamps and status...
}
```

#### Personal Loan Application
```java
@Entity
@Table(name = "personal_loan_applications")
@Data @NoArgsConstructor @AllArgsConstructor
public class PersonalLoanApplication {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    private Long userId;
    private String applicationNumber; // Pattern: PL-{timestamp}-{random}
    
    // Personal and financial fields...
    
    // Loan Specific
    @Enumerated(EnumType.STRING)
    private LoanPurpose loanPurpose; // DEBT_CONSOLIDATION, HOME_IMPROVEMENT, MEDICAL, OTHER
    private Double loanAmount;
    private Integer termMonths;
    private String purposeDescription;
    
    // Financial verification
    private Double monthlyIncome;
    private Double monthlyExpenses;
    private Double existingDebts;
    
    // Timestamps and status...
}
```

#### Home Equity Application
```java
@Entity
@Table(name = "home_equity_applications")
@Data @NoArgsConstructor @AllArgsConstructor
public class HomeEquityApplication {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    private Long userId;
    private String applicationNumber; // Pattern: HE-{timestamp}-{random}
    
    // Personal fields...
    
    // Loan Information
    private Double requestedAmount;
    private Integer termMonths;
    private String loanPurpose;
    
    // Property Information
    private String propertyAddress;
    private String propertyCity;
    private String propertyState;
    private String propertyZipCode;
    private String propertyType;
    private Double propertyValue;
    private Double purchasePrice;
    private Integer yearPurchased;
    
    // Existing Mortgage
    private Double currentMortgageBalance;
    private Double firstMortgageBalance;
    private String firstMortgageLender;
    private Double firstMortgagePayment;
    private Double secondMortgageBalance;
    private String secondMortgageLender;
    
    // Timestamps and status...
}
```

### 2. REST Controllers with Validation

Each controller should:
- Use `@RestController` with base path
- Add `@Validated` for request validation
- Extract `X-User-Id` from headers
- Return proper HTTP status codes
- Handle exceptions gracefully

Example pattern:
```java
@RestController
@RequestMapping("/applications/account")
@Validated
public class AccountApplicationController {
    
    @PostMapping
    public ResponseEntity<ApplicationResponse> submitApplication(
            @RequestHeader("X-User-Id") Long userId,
            @Valid @RequestBody AccountApplicationRequest request) {
        ApplicationResponse response = service.submitApplication(userId, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
    
    @GetMapping
    public ResponseEntity<Page<ApplicationResponse>> getUserApplications(
            @RequestHeader("X-User-Id") Long userId,
            Pageable pageable) {
        Page<ApplicationResponse> applications = service.getUserApplications(userId, pageable);
        return ResponseEntity.ok(applications);
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<ApplicationResponse> getApplication(
            @PathVariable Long id,
            @RequestHeader("X-User-Id") Long userId) {
        ApplicationResponse response = service.getApplication(id, userId);
        return ResponseEntity.ok(response);
    }
}
```

### 3. Service Layer with Business Logic

Implement:
- Application submission with unique number generation
- Status transitions (DRAFT → PENDING → APPROVED/REJECTED)
- Validation rules (credit score, income requirements)
- Async messaging (publish to RabbitMQ on status change)
- Document handling (save to S3)

### 4. Repository Layer
- Extend `JpaRepository<Entity, Long>`
- Custom queries with `@Query` for complex filters
- Pagination support

### 5. DTOs (Request/Response)
- Separate DTOs for requests and responses
- Use `@Valid` annotations for validation
- Map entities to DTOs with ModelMapper or manual mapping

---

## OpenAPI/Swagger Implementation (YAML-Based)

### CRITICAL: Use YAML Specifications, NOT Annotations

Create `src/main/resources/openapi/<service>-api.yml` for each service:

```yaml
openapi: 3.0.3
info:
  title: Application Service API
  version: 1.0.0
  description: Banking Application Management Service
  contact:
    name: FinTech Development Team
    email: dev@fintech-demo.com

servers:
  - url: http://localhost:8086
    description: Local Development
  - url: http://localhost:8080/api
    description: API Gateway

tags:
  - name: Account Applications
    description: Account opening applications
  - name: Credit Card Applications
    description: Credit card applications

paths:
  /applications/account:
    post:
      tags:
        - Account Applications
      summary: Submit account application
      operationId: submitAccountApplication
      parameters:
        - name: X-User-Id
          in: header
          required: true
          schema:
            type: integer
            format: int64
      requestBody:
        required: true
        content:
          application/json:
            schema:
              $ref: '#/components/schemas/AccountApplicationRequest'
      responses:
        '201':
          description: Created
          content:
            application/json:
              schema:
                $ref: '#/components/schemas/ApplicationResponse'
    
    get:
      tags:
        - Account Applications
      summary: Get user's applications
      parameters:
        - name: X-User-Id
          in: header
          required: true
          schema:
            type: integer
        - name: page
          in: query
          schema:
            type: integer
            default: 0
        - name: size
          in: query
          schema:
            type: integer
            default: 10
      responses:
        '200':
          description: Success

components:
  schemas:
    AccountApplicationRequest:
      type: object
      required:
        - firstName
        - lastName
        - email
        - accountType
      properties:
        firstName:
          type: string
          minLength: 2
          maxLength: 50
        lastName:
          type: string
        email:
          type: string
          format: email
        accountType:
          type: string
          enum: [CHECKING, SAVINGS, BUSINESS]
        # ... all other fields
    
    ApplicationResponse:
      type: object
      properties:
        id:
          type: integer
          format: int64
        applicationNumber:
          type: string
        status:
          type: string
        # ... all fields
```

### SpringDoc Configuration

**pom.xml dependencies:**
```xml
<dependency>
    <groupId>org.springdoc</groupId>
    <artifactId>springdoc-openapi-starter-webmvc-ui</artifactId>
    <version>2.2.0</version>
</dependency>
<dependency>
    <groupId>io.swagger.parser.v3</groupId>
    <artifactId>swagger-parser</artifactId>
    <version>2.1.16</version>
</dependency>
```

**Configuration class:**
```java
@Configuration
public class OpenApiConfig {
    
    @Bean
    public OpenAPI customOpenAPI() {
        try {
            ClassPathResource resource = new ClassPathResource("openapi/application-service-api.yml");
            
            String yamlContent;
            try (InputStream inputStream = resource.getInputStream()) {
                yamlContent = new String(inputStream.readAllBytes(), StandardCharsets.UTF_8);
            }
            
            ParseOptions parseOptions = new ParseOptions();
            parseOptions.setResolve(true);
            parseOptions.setResolveFully(true);
            
            return new OpenAPIV3Parser().readContents(yamlContent, null, parseOptions).getOpenAPI();
            
        } catch (IOException e) {
            throw new RuntimeException("Failed to load OpenAPI specification", e);
        }
    }
}
```

**application.yml:**
```yaml
springdoc:
  api-docs:
    path: /api-docs
    enabled: true
  swagger-ui:
    path: /swagger-ui.html
    enabled: true
    operationsSorter: method
    tagsSorter: alpha
```

---

## Database Schema Scripts

### Database Creation (01-create-databases.sql)
```sql
CREATE DATABASE auth_db;
CREATE DATABASE application_db;
CREATE DATABASE transaction_db;
CREATE DATABASE account_db;
CREATE DATABASE notification_db;
CREATE DATABASE saga_db;
```

### Application Service Schema (08-application-schema.sql)
```sql
-- Account Applications
CREATE TABLE account_applications (
    id BIGSERIAL PRIMARY KEY,
    user_id BIGINT NOT NULL,
    application_number VARCHAR(100) UNIQUE NOT NULL,
    status VARCHAR(20) NOT NULL,
    
    -- Personal Information
    first_name VARCHAR(50) NOT NULL,
    last_name VARCHAR(50) NOT NULL,
    middle_name VARCHAR(50),
    date_of_birth DATE NOT NULL,
    ssn VARCHAR(11) NOT NULL,
    email VARCHAR(100) NOT NULL,
    phone_number VARCHAR(15) NOT NULL,
    
    -- Address
    street_address VARCHAR(200),
    city VARCHAR(100),
    state VARCHAR(50),
    zip_code VARCHAR(10),
    country VARCHAR(100),
    residence_type VARCHAR(50),
    years_at_address INT,
    months_at_address INT,
    
    -- Employment
    employment_status VARCHAR(50),
    employer VARCHAR(100),
    occupation VARCHAR(100),
    years_employed INT,
    months_employed INT,
    annual_income DECIMAL(15,2),
    
    -- Account Specific
    account_type VARCHAR(20) NOT NULL,
    initial_deposit DECIMAL(15,2),
    purpose_of_account TEXT,
    
    -- Review
    review_notes TEXT,
    rejection_reason TEXT,
    reviewed_by VARCHAR(100),
    
    -- Timestamps
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    submitted_at TIMESTAMP,
    reviewed_at TIMESTAMP,
    approved_at TIMESTAMP,
    
    CONSTRAINT chk_account_status CHECK (status IN ('DRAFT', 'PENDING', 'APPROVED', 'REJECTED', 'CANCELLED'))
);

CREATE INDEX idx_account_user_id ON account_applications(user_id);
CREATE INDEX idx_account_status ON account_applications(status);

-- Credit Card Applications
CREATE TABLE credit_card_applications (
    id BIGSERIAL PRIMARY KEY,
    user_id BIGINT NOT NULL,
    application_number VARCHAR(100) UNIQUE NOT NULL,
    status VARCHAR(20) NOT NULL,
    
    -- Personal fields (same as above)
    first_name VARCHAR(50) NOT NULL,
    last_name VARCHAR(50) NOT NULL,
    -- ... all personal/address fields ...
    
    -- Financial
    annual_income DECIMAL(15,2),
    credit_score INT,
    monthly_housing_payment DECIMAL(15,2),
    other_monthly_debt_payments DECIMAL(15,2),
    has_bankruptcy BOOLEAN DEFAULT FALSE,
    has_foreclosure BOOLEAN DEFAULT FALSE,
    
    -- Card Specific
    card_type VARCHAR(20) NOT NULL,
    requested_credit_limit DECIMAL(15,2) NOT NULL,
    has_balance_transfer BOOLEAN DEFAULT FALSE,
    balance_transfer_amount DECIMAL(15,2),
    has_authorized_users BOOLEAN DEFAULT FALSE,
    number_of_authorized_users INT,
    other_credit_card_debt DECIMAL(15,2),
    total_monthly_debt_payments DECIMAL(15,2),
    
    -- Timestamps (same pattern)
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    
    CONSTRAINT chk_card_type CHECK (card_type IN ('PLATINUM', 'GOLD', 'STANDARD'))
);

-- Similar tables for vehicle_loan_applications, personal_loan_applications, home_equity_applications
-- Follow same pattern with appropriate fields for each loan type
```

---

## Docker Configuration

### Service Dockerfile (Multi-stage build)
```dockerfile
FROM maven:3.9.5-eclipse-temurin-17 AS build
WORKDIR /app
COPY pom.xml .
RUN mvn dependency:go-offline -B
COPY src ./src
RUN mvn clean package -Dmaven.test.skip=true

FROM eclipse-temurin:17-jre-alpine
WORKDIR /app
COPY --from=build /app/target/*.jar app.jar
EXPOSE 8086
ENTRYPOINT ["java", "-jar", "app.jar"]
```

### docker-compose.infrastructure.yml
```yaml
version: '3.8'

services:
  postgres:
    image: postgres:15-alpine
    container_name: fintech-postgres
    environment:
      POSTGRES_USER: postgres
      POSTGRES_PASSWORD: fintech123
      POSTGRES_DB: postgres
    ports:
      - "5432:5432"
    volumes:
      - postgres_data:/var/lib/postgresql/data
    healthcheck:
      test: ["CMD-SHELL", "pg_isready -U postgres"]
      interval: 10s
      timeout: 5s
      retries: 5

  rabbitmq:
    image: rabbitmq:3-management-alpine
    container_name: fintech-rabbitmq
    environment:
      RABBITMQ_DEFAULT_USER: guest
      RABBITMQ_DEFAULT_PASS: guest
    ports:
      - "5672:5672"
      - "15672:15672"
    healthcheck:
      test: rabbitmq-diagnostics -q ping
      interval: 30s
      timeout: 10s
      retries: 5

volumes:
  postgres_data:
```

### docker-compose.yml (All Services)
```yaml
version: '3.8'

services:
  application-service:
    build:
      context: ./backend/application-service
      dockerfile: Dockerfile
    container_name: application-service
    ports:
      - "8086:8086"
    environment:
      SPRING_PROFILES_ACTIVE: docker
      SPRING_DATASOURCE_URL: jdbc:postgresql://postgres:5432/application_db
      SPRING_DATASOURCE_USERNAME: postgres
      SPRING_DATASOURCE_PASSWORD: fintech123
      SPRING_RABBITMQ_HOST: rabbitmq
    depends_on:
      postgres:
        condition: service_healthy
      rabbitmq:
        condition: service_healthy
    networks:
      - fintech-network

  auth-service:
    build: ./backend/auth-service
    ports:
      - "8081:8081"
    # Similar configuration

  api-gateway:
    build: ./backend/api-gateway
    ports:
      - "8080:8080"
    depends_on:
      - auth-service
      - application-service

  frontend:
    build: ./frontend/fintech-dashboard
    ports:
      - "4200:80"
    depends_on:
      - api-gateway

networks:
  fintech-network:
    driver: bridge
```

---

## Frontend Implementation (Angular)

### Application Form Component Structure

```typescript
// account-application-form.component.ts
@Component({
  selector: 'app-account-application-form',
  standalone: true,
  imports: [ReactiveFormsModule, CommonModule, /* Material modules */],
  templateUrl: './account-application-form.component.html'
})
export class AccountApplicationFormComponent implements OnInit {
  applicationForm!: FormGroup;
  loading = false;
  errorMessage = '';
  
  constructor(
    private fb: FormBuilder,
    private applicationService: ApplicationService,
    private router: Router
  ) {}
  
  ngOnInit() {
    this.initializeForm();
  }
  
  initializeForm() {
    this.applicationForm = this.fb.group({
      // Personal Information
      firstName: ['', [Validators.required, Validators.minLength(2)]],
      lastName: ['', [Validators.required]],
      email: ['', [Validators.required, Validators.email]],
      phoneNumber: ['', [Validators.required, Validators.pattern(/^\d{3}-\d{3}-\d{4}$/)]],
      dateOfBirth: ['', [Validators.required]],
      ssn: ['', [Validators.required, Validators.pattern(/^\d{3}-\d{2}-\d{4}$/)]],
      
      // Address
      streetAddress: ['', [Validators.required]],
      city: ['', [Validators.required]],
      state: ['', [Validators.required]],
      zipCode: ['', [Validators.required, Validators.pattern(/^\d{5}$/)]],
      country: ['USA', [Validators.required]],
      
      // Employment
      employmentStatus: ['', [Validators.required]],
      employer: [''],
      annualIncome: ['', [Validators.required, Validators.min(0)]],
      
      // Account Specific
      accountType: ['', [Validators.required]],
      initialDeposit: ['', [Validators.required, Validators.min(100)]]
    });
  }
  
  onSubmit() {
    if (this.applicationForm.invalid) {
      this.applicationForm.markAllAsTouched();
      return;
    }
    
    this.loading = true;
    this.applicationService.submitAccountApplication(this.applicationForm.value)
      .subscribe({
        next: (response) => {
          this.router.navigate(['/applications', response.id]);
        },
        error: (error) => {
          this.errorMessage = error.error?.message || 'Submission failed';
          this.loading = false;
        }
      });
  }
}
```

### Application Service
```typescript
@Injectable({ providedIn: 'root' })
export class ApplicationService {
  private apiUrl = environment.apiUrl + '/applications';
  
  constructor(private http: HttpClient) {}
  
  submitAccountApplication(data: AccountApplicationRequest): Observable<ApplicationResponse> {
    return this.http.post<ApplicationResponse>(`${this.apiUrl}/account`, data);
  }
  
  getUserApplications(page = 0, size = 10): Observable<Page<ApplicationResponse>> {
    return this.http.get<Page<ApplicationResponse>>(`${this.apiUrl}/account`, {
      params: { page: page.toString(), size: size.toString() }
    });
  }
  
  getApplication(id: number): Observable<ApplicationResponse> {
    return this.http.get<ApplicationResponse>(`${this.apiUrl}/account/${id}`);
  }
}
```

### Auth Interceptor
```typescript
@Injectable()
export class AuthInterceptor implements HttpInterceptor {
  constructor(private authService: AuthService) {}
  
  intercept(req: HttpRequest<any>, next: HttpHandler): Observable<HttpEvent<any>> {
    const userId = this.authService.getUserId();
    
    if (userId) {
      req = req.clone({
        setHeaders: {
          'X-User-Id': userId.toString()
        }
      });
    }
    
    return next.handle(req);
  }
}
```

---

## Project Setup Scripts

### PowerShell Scripts

**start-infrastructure.ps1:**
```powershell
Write-Host "Starting infrastructure services..." -ForegroundColor Green
docker-compose -f docker/docker-compose.infrastructure.yml up -d

Write-Host "Waiting for PostgreSQL to be ready..." -ForegroundColor Yellow
Start-Sleep -Seconds 10

Write-Host "Initializing databases..." -ForegroundColor Green
Get-ChildItem database/scripts/*.sql | ForEach-Object {
    Write-Host "Executing: $($_.Name)" -ForegroundColor Cyan
    Get-Content $_.FullName | docker exec -i fintech-postgres psql -U postgres
}

Write-Host "Infrastructure setup complete!" -ForegroundColor Green
```

**start-backend.ps1:**
```powershell
Write-Host "Building and starting backend services..." -ForegroundColor Green
docker-compose -f docker/docker-compose.yml up -d --build

Write-Host "Waiting for services to start..." -ForegroundColor Yellow
Start-Sleep -Seconds 20

Write-Host "Services status:" -ForegroundColor Green
docker-compose -f docker/docker-compose.yml ps
```

---

## Application Configuration Files

### application.yml (Docker profile)
```yaml
server:
  port: 8086

spring:
  application:
    name: application-service
  
  datasource:
    url: jdbc:postgresql://postgres:5432/application_db
    username: postgres
    password: fintech123
    driver-class-name: org.postgresql.Driver
  
  jpa:
    hibernate:
      ddl-auto: update
    show-sql: true
    properties:
      hibernate:
        dialect: org.hibernate.dialect.PostgreSQLDialect
        format_sql: true
  
  rabbitmq:
    host: rabbitmq
    port: 5672
    username: guest
    password: guest

# SpringDoc OpenAPI
springdoc:
  api-docs:
    path: /api-docs
    enabled: true
  swagger-ui:
    path: /swagger-ui.html
    enabled: true
    operationsSorter: method
    tagsSorter: alpha

# Application Configuration
application:
  credit-score:
    min-for-approval: 650
  loan:
    vehicle:
      max-amount: 100000
      max-term-months: 84
    personal:
      max-amount: 50000
      max-term-months: 60

management:
  endpoints:
    web:
      exposure:
        include: health,info,metrics
```

---

## Testing Requirements

### Unit Tests
- Service layer with Mockito
- Repository tests with H2 database
- Controller tests with MockMvc
- Validation tests for all DTOs

### Integration Tests
- Full REST API tests
- Database integration with Testcontainers
- RabbitMQ message publishing tests

---

## Key Implementation Rules

1. **YAML-First for API Docs**: Never use `@Operation`, `@Tag`, `@ApiResponse` annotations. Always use YAML files in `src/main/resources/openapi/`

2. **Database Per Service**: Each microservice must have its own database. No shared databases.

3. **Async Messaging**: Use RabbitMQ for service-to-service communication. Publish events on status changes.

4. **Header-Based Auth**: Use `X-User-Id` header for user identification (from API Gateway after JWT validation)

5. **Validation**: Use Jakarta Bean Validation (`@Valid`, `@NotNull`, `@Email`, etc.) on DTOs

6. **Error Handling**: Implement `@ControllerAdvice` for global exception handling with proper HTTP status codes

7. **Docker Multi-Stage**: Always use multi-stage builds for smaller images

8. **Health Checks**: Implement health check dependencies in docker-compose

9. **Logging**: Use SLF4J with Logback, structured logging for production

10. **Configuration Management**: Use Spring profiles (dev, docker, prod)

---

## Startup Sequence

```bash
# 1. Start infrastructure
cd docker
docker-compose -f docker-compose.infrastructure.yml up -d

# 2. Initialize databases
docker exec -i fintech-postgres psql -U postgres < database/scripts/01-create-databases.sql
# Execute all schema scripts...

# 3. Build and start services
docker-compose -f docker-compose.yml up -d --build

# 4. Verify services
docker-compose ps
docker logs application-service

# 5. Access Swagger UI
# Open: http://localhost:8086/swagger-ui.html
```

---

## Success Criteria

The project is complete when:

1. ✅ All 5 application types (Account, Credit Card, Vehicle Loan, Personal Loan, Home Equity) can be submitted via REST API
2. ✅ Each service has Swagger UI accessible at `/swagger-ui.html`
3. ✅ PostgreSQL databases are created and initialized with proper schemas
4. ✅ Docker containers start without errors and show healthy status
5. ✅ Angular frontend can submit applications and view status
6. ✅ Applications are stored in database with unique application numbers
7. ✅ Validation works on both frontend and backend
8. ✅ RabbitMQ messages are published on application status changes
9. ✅ Health check endpoints return 200 OK
10. ✅ All services are accessible through API Gateway

---

## Additional Features to Implement

### Priority 1 (Core)
- Application status workflow (DRAFT → PENDING → APPROVED/REJECTED)
- Application review/approval endpoints
- User dashboard to view all applications
- Document upload to AWS S3
- Application search and filtering

### Priority 2 (Advanced)
- SAGA pattern for distributed transactions
- Email/SMS notifications on status changes
- Credit score API integration
- Admin portal for application review
- Transaction history tracking

### Priority 3 (Enterprise)
- Kubernetes deployment manifests
- CI/CD pipeline with GitHub Actions
- Monitoring with Prometheus/Grafana
- Centralized logging with ELK stack
- API rate limiting and throttling

---

## Common Issues and Solutions

### Issue 1: Docker build fails
**Solution**: Ensure Docker daemon is running, check Dockerfile syntax, verify network connectivity

### Issue 2: Database connection refused
**Solution**: Wait for PostgreSQL health check, verify connection strings, check network configuration

### Issue 3: Swagger UI shows empty
**Solution**: Verify YAML file exists in resources, check OpenApiConfig bean creation, review logs for parsing errors

### Issue 4: Frontend CORS errors
**Solution**: Add CORS configuration in Spring Boot with allowed origins, headers, and methods

### Issue 5: RabbitMQ connection timeout
**Solution**: Ensure RabbitMQ is healthy, check depends_on configuration, verify credentials

---

## Final Notes

This prompt provides a complete blueprint for recreating the FinTech microservices platform. Follow the structure, patterns, and configurations exactly as described. The YAML-based OpenAPI approach is critical - avoid annotation-based Swagger documentation. Each service should be independently deployable, scalable, and maintainable following microservices best practices.

**Estimated Development Time**: 40-60 hours for complete implementation with all 5 application types, frontend, and Docker setup.

**Recommended Development Order**:
1. Infrastructure setup (Docker, databases)
2. Application Service (all 5 types)
3. Auth Service
4. API Gateway
5. Frontend (Angular)
6. Additional services (Transaction, Account, Notification)
7. SAGA Orchestrator for distributed transactions

Good luck building the FinTech platform! 🚀
