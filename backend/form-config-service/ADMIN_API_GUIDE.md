# Form Builder Admin API Documentation

## Overview

The Form Builder Admin API provides comprehensive endpoints for managing dynamic form configurations, pages, fields, routes, and conditional rules. This service enables SUPERADMIN users to create and manage forms through a visual builder interface without writing code.

## Service Information

- **Service Name**: form-config-service
- **Port**: 8087
- **Context Path**: /
- **Swagger UI**: http://localhost:8087/swagger-ui.html
- **OpenAPI Spec**: http://localhost:8087/api-docs
- **OpenAPI YAML**: `src/main/resources/openapi/form-builder-admin-api.yml`

## Architecture

### Components

1. **Controllers**
   - `FormRuntimeController` - Runtime APIs for fetching and rendering forms
   - `FormAdminController` - Admin APIs for form builder management

2. **Services**
   - `FormRuntimeService` - Form loading and runtime logic
   - `ConditionalLogicEngine` - Rule evaluation engine (12 operators)
   - `FormAdminService` - CRUD operations with audit logging

3. **Entities** (9 tables)
   - `FormDefinition` - Main form metadata with status (DRAFT/PUBLISHED/ARCHIVED)
   - `FormPage` - Multi-page definitions with sequencing
   - `FormField` - Field configurations with JSONB properties
   - `FormRoute` - Navigation flow (NEXT, PREVIOUS, CONDITIONAL, SKIP)
   - `ConditionalRule` - Show/hide logic with 12 operators
   - `FormVersion` - Complete JSON snapshots for rollback
   - `ProductConfiguration` - Product-to-form mapping
   - `FormAuditLog` - Complete change tracking
   - `FormAdminRole` - SUPERADMIN, ADMIN, VIEWER roles

## API Categories

### 1. Form Management APIs

Create, read, update, delete, publish, and clone form definitions.

#### Endpoints

```
GET    /api/admin/forms                  - List all forms (paginated)
POST   /api/admin/forms                  - Create new form
GET    /api/admin/forms/{formId}         - Get form details
PUT    /api/admin/forms/{formId}         - Update form
DELETE /api/admin/forms/{formId}         - Delete/Archive form
POST   /api/admin/forms/{formId}/publish - Publish form
POST   /api/admin/forms/{formId}/clone   - Clone form
```

#### Example: Create Form

**Request:**
```bash
curl -X POST http://localhost:8087/api/admin/forms \
  -H "Content-Type: application/json" \
  -H "X-User-Name: admin" \
  -d '{
    "formType": "PERSONAL_LOAN_APPLICATION",
    "formName": "Personal Loan Application Form",
    "description": "Application form for personal loans",
    "category": "lending",
    "isMultiPage": true,
    "allowSaveProgress": true,
    "requiresAuthentication": true
  }'
```

**Response:**
```json
{
  "id": 1,
  "formType": "PERSONAL_LOAN_APPLICATION",
  "formName": "Personal Loan Application Form",
  "status": "DRAFT",
  "version": 1,
  "isMultiPage": true,
  "pages": [],
  "routes": [],
  "createdBy": "admin",
  "createdAt": "2025-11-15T10:30:00"
}
```

#### Example: List Forms with Filtering

**Request:**
```bash
curl -X GET "http://localhost:8087/api/admin/forms?page=0&size=20&status=DRAFT&search=loan" \
  -H "X-User-Name: admin"
```

**Response:**
```json
{
  "content": [
    {
      "id": 1,
      "formType": "PERSONAL_LOAN_APPLICATION",
      "formName": "Personal Loan Application Form",
      "status": "DRAFT",
      "version": 1,
      "pageCount": 3,
      "fieldCount": 15,
      "createdBy": "admin",
      "createdAt": "2025-11-15T10:30:00"
    }
  ],
  "totalElements": 1,
  "totalPages": 1,
  "currentPage": 0
}
```

### 2. Page Management APIs

Manage multi-page form structure with sequencing.

#### Endpoints

```
GET    /api/admin/forms/{formId}/pages           - List pages
POST   /api/admin/forms/{formId}/pages           - Create page
GET    /api/admin/forms/{formId}/pages/{pageId}  - Get page details
PUT    /api/admin/forms/{formId}/pages/{pageId}  - Update page
DELETE /api/admin/forms/{formId}/pages/{pageId}  - Delete page
PUT    /api/admin/forms/{formId}/pages/reorder   - Reorder pages
```

#### Example: Create Page

**Request:**
```bash
curl -X POST http://localhost:8087/api/admin/forms/1/pages \
  -H "Content-Type: application/json" \
  -H "X-User-Name: admin" \
  -d '{
    "pageKey": "personal_information",
    "pageTitle": "Personal Information",
    "pageDescription": "Please provide your personal details",
    "sequence": 1,
    "isConditional": false
  }'
```

### 3. Field Management APIs

Create and configure Formly fields with validation rules.

#### Endpoints

```
GET    /api/admin/pages/{pageId}/fields            - List fields
POST   /api/admin/pages/{pageId}/fields            - Create field
GET    /api/admin/pages/{pageId}/fields/{fieldId}  - Get field details
PUT    /api/admin/pages/{pageId}/fields/{fieldId}  - Update field
DELETE /api/admin/pages/{pageId}/fields/{fieldId}  - Delete field
PUT    /api/admin/pages/{pageId}/fields/reorder    - Reorder fields
```

#### Example: Create Field

**Request:**
```bash
curl -X POST http://localhost:8087/api/admin/pages/1/fields \
  -H "Content-Type: application/json" \
  -H "X-User-Name: admin" \
  -d '{
    "fieldKey": "annual_income",
    "fieldLabel": "Annual Income",
    "fieldType": "input",
    "inputType": "number",
    "displayOrder": 1,
    "isRequired": true,
    "placeholder": "Enter your annual income",
    "helpText": "Please provide your total annual income",
    "validationRules": {
      "min": 0,
      "max": 10000000
    },
    "templateOptions": {
      "type": "number",
      "addonLeft": "$"
    }
  }'
```

### 4. Route Management APIs

Define conditional navigation between pages.

#### Endpoints

```
GET    /api/admin/forms/{formId}/routes            - List routes
POST   /api/admin/forms/{formId}/routes            - Create route
PUT    /api/admin/forms/{formId}/routes/{routeId}  - Update route
DELETE /api/admin/forms/{formId}/routes/{routeId}  - Delete route
```

### 5. Rule Management APIs

Create conditional visibility rules for fields.

#### Endpoints

```
GET    /api/admin/fields/{fieldId}/rules          - List rules
POST   /api/admin/fields/{fieldId}/rules          - Create rule
PUT    /api/admin/fields/{fieldId}/rules/{ruleId} - Update rule
DELETE /api/admin/fields/{fieldId}/rules/{ruleId} - Delete rule
POST   /api/admin/rules/test                      - Test rule evaluation
```

#### Supported Operators

- `EQUALS` - Field value equals comparison value
- `NOT_EQUALS` - Field value does not equal comparison value
- `GREATER_THAN` - Field value is greater than comparison value
- `LESS_THAN` - Field value is less than comparison value
- `GREATER_THAN_OR_EQUALS` - Field value is greater than or equal to comparison value
- `LESS_THAN_OR_EQUALS` - Field value is less than or equal to comparison value
- `CONTAINS` - Field value contains comparison value
- `NOT_CONTAINS` - Field value does not contain comparison value
- `IN` - Field value is in the list of comparison values
- `NOT_IN` - Field value is not in the list of comparison values
- `IS_EMPTY` - Field value is empty or null
- `IS_NOT_EMPTY` - Field value is not empty or null

#### Supported Actions

- `SHOW` - Show the target field
- `HIDE` - Hide the target field
- `ENABLE` - Enable the target field
- `DISABLE` - Disable the target field
- `REQUIRE` - Make the target field required
- `OPTIONAL` - Make the target field optional
- `SKIP` - Skip the target page

### 6. Version Control APIs

Manage form versions with rollback capability.

#### Endpoints

```
GET  /api/admin/forms/{formId}/versions                 - List versions
POST /api/admin/forms/{formId}/versions                 - Create version
GET  /api/admin/forms/{formId}/versions/{version}       - Get version
POST /api/admin/forms/{formId}/versions/{version}/rollback - Rollback
GET  /api/admin/forms/{formId}/versions/compare         - Compare versions
```

### 7. Product Configuration APIs

Map products to forms with custom settings.

#### Endpoints

```
GET    /api/admin/products              - List product configs
POST   /api/admin/products              - Create product config
GET    /api/admin/products/{productId}  - Get product config
PUT    /api/admin/products/{productId}  - Update product config
DELETE /api/admin/products/{productId}  - Delete product config
```

## Authentication

All Admin APIs require authentication via JWT Bearer token:

```bash
Authorization: Bearer <jwt-token>
```

The username is passed via header for audit logging:

```bash
X-User-Name: admin
```

## Form Lifecycle

1. **DRAFT** - Form is being created/edited
   - Can be modified freely
   - Not available for runtime use
   - Can be deleted

2. **PUBLISHED** - Form is live and available
   - Creates automatic version snapshot
   - Read-only (must clone to modify)
   - Cannot be deleted (must archive first)

3. **ARCHIVED** - Form is no longer active
   - Not available for runtime use
   - Can be restored by changing status

## Publishing Workflow

```
Create Form (DRAFT)
  ↓
Add Pages
  ↓
Add Fields
  ↓
Configure Routes/Rules
  ↓
Validate Form
  ↓
Publish Form (PUBLISHED)
  ↓
Auto-create Version Snapshot
```

## Validation Rules

Before publishing, the system validates:

1. ✅ Form has at least one page
2. ✅ Each page has at least one field
3. ✅ All required fields are configured
4. ✅ No circular route dependencies
5. ✅ All conditional rules reference valid fields

## Audit Logging

All admin operations are automatically logged:

- **Action**: Type of operation (FORM_CREATED, PAGE_UPDATED, etc.)
- **Performed By**: Username from X-User-Name header
- **Timestamp**: Operation timestamp
- **Changes**: JSON diff of old vs new values
- **Entity**: Target entity type and ID

Query audit logs:
```sql
SELECT * FROM form_audit_log 
WHERE form_definition_id = 1 
ORDER BY performed_at DESC;
```

## Error Handling

### Standard Error Response

```json
{
  "timestamp": "2025-11-15T10:30:00",
  "status": 400,
  "error": "Bad Request",
  "message": "Form type already exists: PERSONAL_LOAN_APPLICATION",
  "path": "/api/admin/forms"
}
```

### Validation Error Response

```json
{
  "timestamp": "2025-11-15T10:30:00",
  "status": 400,
  "error": "Validation Failed",
  "message": "Invalid request parameters",
  "validationErrors": [
    {
      "field": "formType",
      "message": "Form type is required",
      "rejectedValue": null
    }
  ]
}
```

### HTTP Status Codes

- `200 OK` - Successful GET/PUT request
- `201 Created` - Successful POST request
- `204 No Content` - Successful DELETE request
- `400 Bad Request` - Invalid request data
- `401 Unauthorized` - Missing or invalid authentication
- `403 Forbidden` - Insufficient permissions
- `404 Not Found` - Resource not found
- `409 Conflict` - Business rule violation

## Testing with Swagger UI

1. Start the service:
   ```bash
   java -jar target/form-config-service-1.0.0.jar
   ```

2. Open Swagger UI:
   ```
   http://localhost:8087/swagger-ui.html
   ```

3. Authorize (if security is enabled):
   - Click "Authorize" button
   - Enter Bearer token
   - Click "Authorize"

4. Test endpoints:
   - Expand an endpoint
   - Click "Try it out"
   - Fill in parameters
   - Click "Execute"
   - View response

## Database Schema

### Key Tables

**form_definitions**
- Main form metadata
- Status workflow (DRAFT → PUBLISHED → ARCHIVED)
- Version tracking

**form_pages**
- Multi-page structure
- Sequence ordering
- Optional/conditional pages

**form_fields**
- Field definitions with JSONB
- Formly configuration
- Validation rules

**form_routes**
- Page navigation logic
- Conditional routing
- Priority-based evaluation

**conditional_rules**
- Field visibility rules
- 12 operators support
- Action-based (SHOW/HIDE/ENABLE/etc.)

**form_versions**
- Complete configuration snapshots
- Rollback capability
- Change history

**form_audit_log**
- Complete audit trail
- User tracking
- Change diffs

## Integration with Frontend

### Formly Configuration

The API generates Formly-compatible JSON:

```json
{
  "pages": [
    {
      "pageKey": "personal_info",
      "pageTitle": "Personal Information",
      "fields": [
        {
          "key": "firstName",
          "type": "input",
          "templateOptions": {
            "label": "First Name",
            "placeholder": "Enter first name",
            "required": true
          },
          "validation": {
            "messages": {
              "required": "First name is required"
            }
          }
        }
      ]
    }
  ]
}
```

### Runtime API Integration

Frontend fetches form configuration:

```typescript
// Fetch form configuration
const formConfig = await fetch(
  'http://localhost:8087/api/forms/PERSONAL_LOAN_APPLICATION/runtime'
).then(r => r.json());

// Render with Formly
this.fields = formConfig.pages[0].fields;
```

## Performance Considerations

1. **Caching**: Forms are cached for 1 hour (configurable)
2. **Lazy Loading**: Related entities loaded on-demand
3. **Pagination**: All list endpoints support pagination
4. **Indexing**: Key fields indexed for fast queries
5. **Connection Pooling**: HikariCP with max 10 connections

## Security Best Practices

1. ✅ Use HTTPS in production
2. ✅ Implement JWT authentication
3. ✅ Validate user roles (SUPERADMIN, ADMIN, VIEWER)
4. ✅ Sanitize all inputs
5. ✅ Use parameterized queries
6. ✅ Enable CORS only for trusted origins
7. ✅ Log all admin operations
8. ✅ Implement rate limiting

## Monitoring

### Health Check

```bash
curl http://localhost:8087/actuator/health
```

### Metrics

```bash
curl http://localhost:8087/actuator/metrics
```

## Deployment

### Local Development

```bash
# Build
mvn clean package -DskipTests

# Run
java -jar target/form-config-service-1.0.0.jar
```

### Docker

```bash
# Build image
docker build -t form-config-service:1.0.0 .

# Run container
docker run -p 8087:8087 \
  -e SPRING_DATASOURCE_URL=jdbc:postgresql://db:5432/formconfig_db \
  form-config-service:1.0.0
```

### Docker Compose

```yaml
services:
  form-config-service:
    image: form-config-service:1.0.0
    ports:
      - "8087:8087"
    environment:
      SPRING_DATASOURCE_URL: jdbc:postgresql://postgres:5432/formconfig_db
      SPRING_DATASOURCE_USERNAME: postgres
      SPRING_DATASOURCE_PASSWORD: fintech123
    depends_on:
      - postgres
```

## Troubleshooting

### Common Issues

**Issue: Port 8087 already in use**
```bash
# Find process using port
netstat -ano | findstr :8087

# Kill process
taskkill /PID <pid> /F
```

**Issue: Database connection failed**
- Check PostgreSQL is running
- Verify credentials in application.yml
- Ensure database `formconfig_db` exists

**Issue: Swagger UI not loading**
- Verify SpringDoc dependency in pom.xml
- Check application.yml has springdoc configuration
- Access http://localhost:8087/swagger-ui.html (not /swagger-ui)

## Support

For issues or questions:
- Check Swagger UI documentation: http://localhost:8087/swagger-ui.html
- Review OpenAPI spec: `src/main/resources/openapi/form-builder-admin-api.yml`
- Check application logs: `logs/form-config-service.log`

## Version History

### v1.0.0 (2025-11-15)
- ✅ Initial release with 35+ Admin APIs
- ✅ Complete OpenAPI 3.0 specification
- ✅ Form CRUD operations
- ✅ Multi-page support with routing
- ✅ Conditional visibility rules (12 operators)
- ✅ Version control with rollback
- ✅ Comprehensive audit logging
- ✅ Formly integration support
- ✅ Full Swagger UI documentation
