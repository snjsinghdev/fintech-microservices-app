# Form Builder Platform - Implementation Plan

## 🎯 Overview

Transform the fintech application into a fully customizable form builder platform with:
- **Dedicated Form Configuration Microservice** (Port 8087)
- **Multi-page routing with conditional logic**
- **Visual Form Builder for Superadmin**
- **Database-driven configurations with versioning**
- **Product-specific form customization**

---

## 📊 Architecture Components

### 1. Form Configuration Microservice (NEW)

**Technology Stack:**
- Spring Boot 3.2.0
- PostgreSQL (formconfig_db)
- Port: 8087
- Swagger UI: http://localhost:8087/swagger-ui.html

**Key Features:**
✅ Database schema created (09-form-config-schema.sql)
✅ Maven project structure created
✅ Application configuration created
- Entity models (in progress)
- REST API endpoints (pending)
- Form runtime engine (pending)
- Conditional logic engine (pending)

---

## 🗄️ Database Schema

### Core Tables Created:

1. **form_definitions** - Main form metadata
   - Stores form type, name, status (DRAFT/PUBLISHED/ARCHIVED)
   - Links to application types and products
   - Supports versioning with parent_version_id

2. **form_pages** - Multi-page definitions
   - Page title, subtitle, icon
   - Sequence ordering
   - Optional/required flags

3. **form_fields** - Field configurations
   - Field type (input, select, checkbox, datepicker, etc.)
   - Validation rules (JSONB)
   - Formly props (JSONB)
   - Column width for responsive layout

4. **form_routes** - Page navigation logic
   - NEXT, PREVIOUS, CONDITIONAL, SKIP routes
   - Priority-based routing
   - Links pages together

5. **conditional_rules** - Show/hide logic
   - Field visibility rules
   - Page visibility rules
   - Route conditions
   - Operators: EQUALS, NOT_EQUALS, GREATER_THAN, IN, etc.

6. **form_versions** - Version control
   - Full JSON snapshot of each version
   - Rollback capability
   - Active version tracking

7. **product_configurations** - Product mappings
   - Maps forms to products (SAVINGS, CHECKING, PLATINUM_CARD, etc.)
   - Product-specific settings

8. **form_audit_log** - Change tracking
   - All admin actions logged
   - Detailed change information

9. **form_admin_roles** - Access control
   - SUPERADMIN, ADMIN, VIEWER roles
   - Granular permissions

---

## 🔌 REST API Endpoints (To Be Implemented)

### Runtime APIs (For Frontend)
```
GET  /api/forms/{formType}/runtime          # Get form config for rendering
GET  /api/forms/{formType}/pages           # Get all pages with routes
POST /api/forms/{formType}/validate-page   # Validate page data
GET  /api/forms/{formType}/next-page       # Get next page based on rules
```

### Form Builder APIs (For Superadmin)
```
# Form Management
GET    /api/admin/forms                    # List all forms
POST   /api/admin/forms                    # Create new form
GET    /api/admin/forms/{id}               # Get form details
PUT    /api/admin/forms/{id}               # Update form
DELETE /api/admin/forms/{id}               # Delete form
POST   /api/admin/forms/{id}/publish       # Publish form
POST   /api/admin/forms/{id}/clone         # Clone form

# Page Management
POST   /api/admin/forms/{formId}/pages     # Add page
PUT    /api/admin/forms/{formId}/pages/{id}# Update page
DELETE /api/admin/forms/{formId}/pages/{id}# Delete page
PUT    /api/admin/forms/{formId}/pages/reorder # Reorder pages

# Field Management
POST   /api/admin/pages/{pageId}/fields    # Add field
PUT    /api/admin/pages/{pageId}/fields/{id}# Update field
DELETE /api/admin/pages/{pageId}/fields/{id}# Delete field
PUT    /api/admin/pages/{pageId}/fields/reorder # Reorder fields

# Route Management
POST   /api/admin/forms/{formId}/routes    # Add route
PUT    /api/admin/routes/{id}              # Update route
DELETE /api/admin/routes/{id}              # Delete route

# Rule Management
POST   /api/admin/forms/{formId}/rules     # Add rule
PUT    /api/admin/rules/{id}               # Update rule
DELETE /api/admin/rules/{id}               # Delete rule
POST   /api/admin/rules/{id}/test          # Test rule logic

# Version Management
GET    /api/admin/forms/{formId}/versions  # List versions
POST   /api/admin/forms/{formId}/versions/create # Create version
POST   /api/admin/forms/{formId}/versions/{version}/rollback # Rollback

# Product Management
GET    /api/admin/products                 # List products
POST   /api/admin/products                 # Create product
PUT    /api/admin/products/{id}            # Update product
```

---

## 🎨 Frontend Components (To Be Implemented)

### 1. Form Builder UI (Superadmin Only)

**Components:**
- `FormBuilderDashboardComponent` - Main dashboard
- `FormEditorComponent` - Drag-drop form designer
- `PageManagerComponent` - Multi-page management
- `FieldEditorComponent` - Field configuration
- `RouteTableEditorComponent` - Visual routing editor
- `ConditionalRuleBuilderComponent` - Rule creation UI
- `FormPreviewComponent` - Live preview
- `VersionHistoryComponent` - Version management

**Features:**
- **Drag & Drop** - Reorder pages and fields
- **Live Preview** - See changes in real-time
- **Rule Builder** - Visual interface for conditions
  - "Show field X when field Y equals Z"
  - "Skip page B when product is SAVINGS"
- **Page Flow Diagram** - Visual route map
- **Field Library** - Pre-built field templates
- **Validation Builder** - Visual validation rules
- **Import/Export** - JSON import/export

### 2. Enhanced Dynamic Form Component

**New Features:**
- Multi-page stepper navigation
- Progress indicator
- Save draft functionality
- Dynamic field visibility
- Dynamic page visibility
- Route evaluation
- Breadcrumb navigation
- Page validation before next
- Back button with data retention

**Example Usage:**
```typescript
<app-dynamic-form
  [formType]="'account-opening'"
  [productCode]="'SAVINGS'"
  [userId]="currentUserId"
  (formSubmit)="onSubmit($event)"
  (formSaveDraft)="onSaveDraft($event)"
  (formCancel)="onCancel()">
</app-dynamic-form>
```

---

## 🔐 Authentication & Authorization

### New Role: SUPERADMIN

**Permissions:**
- Access Form Builder UI
- Create/edit/delete forms
- Create/edit/delete pages
- Create/edit/delete fields
- Create/edit/delete routes
- Create/edit/delete rules
- Publish/unpublish forms
- Version management
- View audit logs

**Implementation:**
1. Add SUPERADMIN to auth-service roles
2. Update JWT token to include role
3. Create route guards in Angular
4. API Gateway route protection

---

## 🧩 Conditional Logic Examples

### Field Visibility
```json
{
  "rule_name": "Show employment details for employed",
  "rule_type": "FIELD_VISIBILITY",
  "target_type": "FIELD",
  "target_id": 123,
  "condition_field": "employmentStatus",
  "condition_operator": "EQUALS",
  "condition_value": "Employed",
  "action": "SHOW"
}
```

### Page Visibility
```json
{
  "rule_name": "Skip co-applicant page for non-joint accounts",
  "rule_type": "PAGE_VISIBILITY",
  "target_type": "PAGE",
  "target_id": 456,
  "condition_field": "isJointAccount",
  "condition_operator": "EQUALS",
  "condition_value": "false",
  "action": "SKIP"
}
```

### Product-Specific Routes
```json
{
  "rule_name": "Skip credit check for existing customers",
  "rule_type": "ROUTE_CONDITION",
  "target_type": "ROUTE",
  "target_id": 789,
  "condition_field": "customerType",
  "condition_operator": "EQUALS",
  "condition_value": "EXISTING",
  "action": "SKIP"
}
```

---

## 📋 Implementation Phases

### Phase 1: Backend Foundation ⏳ (2-3 days)
- [x] Database schema designed
- [x] Maven project created
- [ ] Entity models (10 entities)
- [ ] Repository interfaces (10 repositories)
- [ ] Service layer with business logic
- [ ] REST API controllers
- [ ] Form runtime engine
- [ ] Conditional logic evaluator
- [ ] Route resolution engine

### Phase 2: Admin Backend APIs ⏳ (2-3 days)
- [ ] Form CRUD operations
- [ ] Page management
- [ ] Field management
- [ ] Route management
- [ ] Rule management
- [ ] Version control APIs
- [ ] Audit logging
- [ ] Permission checks

### Phase 3: Frontend Runtime ⏳ (2-3 days)
- [ ] Update FormConfigService to call new microservice
- [ ] Enhance DynamicFormComponent for multi-page
- [ ] Implement route evaluation
- [ ] Implement conditional visibility
- [ ] Progress tracking
- [ ] Save draft feature
- [ ] Navigation controls

### Phase 4: Form Builder UI ⏳ (4-5 days)
- [ ] Form Builder dashboard
- [ ] Form editor with drag-drop
- [ ] Page manager
- [ ] Field editor
- [ ] Route table editor
- [ ] Rule builder
- [ ] Live preview
- [ ] Version management UI

### Phase 5: Integration & Testing ⏳ (2-3 days)
- [ ] Migrate existing forms to new system
- [ ] Create default product configurations
- [ ] End-to-end testing
- [ ] Performance optimization
- [ ] Documentation

**Total Estimated Time: 12-17 days**

---

## 🚀 Quick Start (When Complete)

### Start Form Config Service
```powershell
cd e:\demo\backend\form-config-service
mvn spring-boot:run
```

### Initialize Database
```powershell
docker exec -i fintech-postgres psql -U postgres -f /path/to/09-form-config-schema.sql
```

### Access Form Builder
```
URL: http://localhost:4200/admin/form-builder
Login as: superadmin
```

---

## 💡 Advanced Features (Future Enhancements)

### 1. AI-Powered Form Suggestions
- Analyze user drop-off rates
- Suggest field improvements
- Auto-optimize form flow

### 2. A/B Testing
- Test different form layouts
- Compare conversion rates
- Auto-switch to best performer

### 3. Analytics Dashboard
- Form completion rates
- Average time per page
- Field-level analytics
- Drop-off points

### 4. Multi-language Support
- Translate forms to multiple languages
- Language-specific validation
- Locale-based formatting

### 5. Integration Templates
- Pre-built form templates
- Industry-specific forms
- One-click deployment

### 6. Webhook Support
- Notify external systems on events
- Integration with third-party tools
- Real-time form updates

### 7. Mobile App Builder
- Generate React Native forms
- iOS/Android support
- Offline form completion

---

## 📝 Migration Strategy

### Existing Forms → New System

1. **Export Current Configs**
   - Convert JSON files to database records
   - Create form_definitions entries
   - Create form_pages entries
   - Create form_fields entries

2. **Define Routes**
   - Stepper navigation → route_table
   - Next/Previous logic

3. **Extract Rules**
   - Conditional validators → conditional_rules
   - Dynamic field logic

4. **Update Frontend**
   - Point to new API endpoints
   - Use enhanced DynamicFormComponent

### Migration Script (To Be Created)
```powershell
# Run migration
cd e:\demo\backend\form-config-service
mvn spring-boot:run -Dspring-boot.run.arguments="--migrate=true"
```

---

## 🎯 Success Criteria

✅ Forms are 100% database-driven
✅ No hardcoded form logic in frontend
✅ Superadmin can create forms without code
✅ Multi-page forms work seamlessly
✅ Conditional logic works correctly
✅ Version rollback works
✅ All existing forms migrated successfully
✅ Performance: Form loads in < 500ms
✅ Comprehensive API documentation
✅ Full audit trail of changes

---

## 📚 Resources

- **Formly Documentation**: https://formly.dev/
- **JSON Schema**: https://json-schema.org/
- **Spring Boot**: https://spring.io/projects/spring-boot
- **Angular Material**: https://material.angular.io/

---

## 👥 Team Assignments (If Applicable)

- **Backend Developer**: Form Config Service implementation
- **Frontend Developer**: Form Builder UI
- **Database Admin**: Schema optimization
- **QA Engineer**: Test scenarios
- **DevOps**: Docker integration

---

**Status**: Phase 1 - Foundation in progress  
**Next Steps**: Complete entity models and repositories  
**Estimated Completion**: 12-17 days from now
