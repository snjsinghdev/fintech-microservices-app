# Form Configuration Service

**Port:** 8087  
**Database:** formconfig_db (PostgreSQL)  
**Purpose:** Microservice for managing dynamic form configurations with multi-page routing, conditional logic, and versioning

---

## 🎯 Features

### ✅ Implemented

#### 1. **Complete Entity Model**
- 9 JPA entities with full relationships
- JSON support for flexible configuration storage
- Automatic timestamp management
- Cascade operations for parent-child relationships

#### 2. **Runtime API for Frontend**
- `GET /api/forms/{formType}/runtime` - Get complete form configuration
- `POST /api/forms/{formType}/next-page` - Calculate next page based on routes
- `POST /api/forms/{formType}/evaluate-visibility` - Evaluate field visibility rules
- `GET /api/forms/health` - Service health check

#### 3. **Conditional Logic Engine**
Supports 12 operators:
- `EQUALS`, `NOT_EQUALS`
- `GREATER_THAN`, `LESS_THAN`
- `GREATER_THAN_OR_EQUALS`, `LESS_THAN_OR_EQUALS`
- `CONTAINS`, `NOT_CONTAINS`
- `IN`, `NOT_IN`
- `IS_EMPTY`, `IS_NOT_EMPTY`

#### 4. **Multi-Page Routing**
- Sequential navigation
- Conditional routing based on user input
- Priority-based route evaluation
- Skip pages based on conditions

#### 5. **Database Schema**
Complete schema with:
- Form definitions with versioning
- Page definitions with sequencing
- Field configurations (JSONB)
- Route table for navigation
- Conditional rules engine
- Version control with snapshots
- Product configurations
- Audit logging

---

## 📁 Project Structure

```
form-config-service/
├── src/main/java/com/fintech/demo/formconfig/
│   ├── FormConfigServiceApplication.java
│   ├── model/                    # 9 JPA entities
│   │   ├── FormDefinition.java
│   │   ├── FormPage.java
│   │   ├── FormField.java
│   │   ├── FormRoute.java
│   │   ├── ConditionalRule.java
│   │   ├── FormVersion.java
│   │   ├── ProductConfiguration.java
│   │   ├── FormAuditLog.java
│   │   └── FormAdminRole.java
│   ├── repository/               # 9 Spring Data repositories
│   ├── service/                  # Business logic
│   │   ├── FormRuntimeService.java
│   │   └── ConditionalLogicEngine.java
│   ├── controller/               # REST endpoints
│   │   └── FormRuntimeController.java
│   └── dto/                      # Data transfer objects
│       ├── FormRuntimeDto.java
│       ├── PageRuntimeDto.java
│       ├── FieldDto.java
│       ├── RouteDto.java
│       └── RuleDto.java
├── src/main/resources/
│   └── application.yml
├── pom.xml
└── target/
    └── form-config-service-1.0.0.jar  ✅ Built successfully
```

---

## 🚀 Getting Started

### 1. Initialize Database

```powershell
# Create database and schema
docker exec -i fintech-postgres psql -U postgres < e:\demo\database\scripts\09-form-config-schema.sql
```

### 2. Start the Service

```powershell
# Option 1: Using Maven
cd e:\demo\backend\form-config-service
mvn spring-boot:run

# Option 2: Using JAR
java -jar target/form-config-service-1.0.0.jar
```

### 3. Verify Service

```powershell
# Health check
curl http://localhost:8087/api/forms/health

# Swagger UI
http://localhost:8087/swagger-ui.html

# API Docs
http://localhost:8087/api-docs
```

---

## 📊 Database Schema

### Core Tables

1. **form_definitions** - Main form metadata
   - Form type, name, description
   - Application type and product code
   - Status: DRAFT, PUBLISHED, ARCHIVED
   - Version tracking

2. **form_pages** - Multi-page definitions
   - Page key, title, subtitle, icon
   - Sequence ordering
   - Optional/required flags

3. **form_fields** - Field configurations
   - Field type (input, select, checkbox, etc.)
   - Validation rules (JSONB)
   - Formly props (JSONB)
   - Column width for responsive layout

4. **form_routes** - Navigation flow
   - From page → To page
   - Route types: NEXT, PREVIOUS, CONDITIONAL, SKIP
   - Priority for evaluation order

5. **conditional_rules** - Show/hide logic
   - Target: FIELD, PAGE, or ROUTE
   - Condition field and operator
   - Actions: SHOW, HIDE, ENABLE, DISABLE, SKIP

6. **form_versions** - Version control
   - Complete JSON snapshot
   - Change summary
   - Active version tracking

7. **product_configurations** - Product mapping
   - Links forms to products
   - Product-specific settings (JSONB)

8. **form_audit_log** - Change tracking
   - All CRUD operations logged
   - User and timestamp

9. **form_admin_roles** - Access control
   - SUPERADMIN, ADMIN, VIEWER roles
   - Granular permissions (JSONB)

---

## 🔌 API Reference

### Runtime APIs (Frontend)

#### Get Form Configuration
```http
GET /api/forms/{formType}/runtime?productCode=SAVINGS
```

**Response:**
```json
{
  "formType": "account-opening",
  "formName": "Account Opening Application",
  "isMultiPage": true,
  "pages": [
    {
      "pageKey": "personal-info",
      "pageTitle": "Personal Information",
      "sequenceOrder": 1,
      "fields": [
        {
          "fieldKey": "firstName",
          "fieldType": "input",
          "label": "First Name",
          "required": true,
          "validationRules": {
            "minLength": 2,
            "maxLength": 50
          }
        }
      ]
    }
  ],
  "routes": [
    {
      "fromPageKey": "personal-info",
      "toPageKey": "employment",
      "routeType": "NEXT",
      "isDefault": true
    }
  ],
  "rules": [
    {
      "ruleName": "Show employment details",
      "targetType": "FIELD",
      "conditionField": "employmentStatus",
      "conditionOperator": "EQUALS",
      "conditionValue": "Employed",
      "action": "SHOW"
    }
  ]
}
```

#### Get Next Page
```http
POST /api/forms/{formType}/next-page?currentPage=personal-info
Content-Type: application/json

{
  "employmentStatus": "Employed",
  "accountType": "SAVINGS"
}
```

**Response:**
```json
{
  "nextPage": "employment-details"
}
```

#### Evaluate Field Visibility
```http
POST /api/forms/{formType}/evaluate-visibility?pageKey=personal-info
Content-Type: application/json

{
  "employmentStatus": "Employed"
}
```

**Response:**
```json
{
  "employerName": true,
  "yearsEmployed": true,
  "unemploymentReason": false
}
```

---

## 💡 Usage Examples

### Example 1: Simple Multi-Page Form

```sql
-- Create form
INSERT INTO form_definitions (form_type, form_name, is_multi_page, status)
VALUES ('simple-form', 'Simple Application', true, 'PUBLISHED');

-- Add pages
INSERT INTO form_pages (form_definition_id, page_key, page_title, sequence_order)
VALUES 
  (1, 'page1', 'Page 1', 1),
  (1, 'page2', 'Page 2', 2);

-- Add routes
INSERT INTO form_routes (form_definition_id, from_page_id, to_page_id, route_type, is_default)
VALUES (1, 1, 2, 'NEXT', true);

-- Add field
INSERT INTO form_fields (page_id, field_key, field_type, label, sequence_order, required)
VALUES (1, 'name', 'input', 'Your Name', 1, true);
```

### Example 2: Conditional Field Visibility

```sql
-- Rule: Show "employerName" field when employmentStatus = "Employed"
INSERT INTO conditional_rules (
  form_definition_id, 
  rule_name, 
  rule_type, 
  target_type, 
  target_id,
  condition_field, 
  condition_operator, 
  condition_value, 
  action
) VALUES (
  1,
  'Show employer name for employed',
  'FIELD_VISIBILITY',
  'FIELD',
  5,  -- field ID for employerName
  'employmentStatus',
  'EQUALS',
  'Employed',
  'SHOW'
);
```

### Example 3: Conditional Page Skip

```sql
-- Rule: Skip co-applicant page for non-joint accounts
INSERT INTO conditional_rules (
  form_definition_id,
  rule_name,
  rule_type,
  target_type,
  target_id,
  condition_field,
  condition_operator,
  condition_value,
  action
) VALUES (
  1,
  'Skip co-applicant for single accounts',
  'PAGE_VISIBILITY',
  'PAGE',
  3,  -- page ID for co-applicant page
  'isJointAccount',
  'EQUALS',
  'false',
  'SKIP'
);
```

---

## 🛠️ Development

### Build
```powershell
mvn clean package -DskipTests
```

### Run Tests
```powershell
mvn test
```

### Run with Profile
```powershell
mvn spring-boot:run -Dspring-boot.run.profiles=dev
```

---

## 🔧 Configuration

### Database Connection
```yaml
spring:
  datasource:
    url: jdbc:postgresql://localhost:5432/formconfig_db
    username: postgres
    password: fintech123
```

### Logging
```yaml
logging:
  level:
    com.fintech.demo: DEBUG
    org.hibernate.SQL: DEBUG
```

### Custom Properties
```yaml
form-config:
  versioning:
    enabled: true
    max-versions: 10
  cache:
    enabled: true
    ttl: 3600
```

---

## 📈 Next Steps

### Phase 2: Admin APIs (Pending)
- [ ] Form CRUD operations
- [ ] Page management APIs
- [ ] Field management APIs
- [ ] Route management APIs
- [ ] Rule management APIs
- [ ] Version control APIs
- [ ] Product configuration APIs

### Phase 3: Frontend Integration
- [ ] Update FormConfigService to call this microservice
- [ ] Enhance DynamicFormComponent for multi-page
- [ ] Implement conditional visibility in UI
- [ ] Add route evaluation logic

### Phase 4: Form Builder UI
- [ ] Visual form designer
- [ ] Page manager
- [ ] Field editor with drag-drop
- [ ] Route table editor
- [ ] Rule builder
- [ ] Live preview

---

## 🐛 Known Issues

- Admin APIs not yet implemented (CRUD operations for superadmin)
- No authentication/authorization yet (will integrate with auth-service)
- Migration from existing JSON configs to database pending

---

## 📚 Resources

- [Implementation Plan](../../FORM_BUILDER_IMPLEMENTATION_PLAN.md)
- [Database Schema](../../database/scripts/09-form-config-schema.sql)
- [Formly Documentation](https://formly.dev/)
- [Spring Boot](https://spring.io/projects/spring-boot)

---

**Status:** Phase 1 Complete ✅  
**Next:** Implement Admin APIs for Form Builder  
**Estimated Time:** 2-3 days
