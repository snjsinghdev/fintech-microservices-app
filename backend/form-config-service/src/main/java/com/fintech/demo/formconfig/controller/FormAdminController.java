package com.fintech.demo.formconfig.controller;

import com.fintech.demo.formconfig.dto.admin.*;
import com.fintech.demo.formconfig.service.FormAdminService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin/forms")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Form Builder Admin", description = "Admin APIs for managing form configurations, pages, fields, routes and rules")
@SecurityRequirement(name = "bearerAuth")
public class FormAdminController {

    private final FormAdminService formAdminService;

    @GetMapping
    @Operation(
        summary = "List all forms",
        description = "Retrieve paginated list of all form definitions with optional filtering by status, form type, and search text"
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Successfully retrieved forms list"),
        @ApiResponse(responseCode = "401", description = "Unauthorized - Authentication required"),
        @ApiResponse(responseCode = "403", description = "Forbidden - Insufficient permissions")
    })
    public ResponseEntity<Page<FormSummaryDto>> listForms(
        @Parameter(description = "Page number (0-indexed)") 
        @RequestParam(defaultValue = "0") int page,
        
        @Parameter(description = "Page size") 
        @RequestParam(defaultValue = "20") int size,
        
        @Parameter(description = "Filter by form status") 
        @RequestParam(required = false) String status,
        
        @Parameter(description = "Filter by form type") 
        @RequestParam(required = false) String formType,
        
        @Parameter(description = "Search in form name and description") 
        @RequestParam(required = false) String search,
        
        @Parameter(description = "Sort field (createdAt, formName, etc.)") 
        @RequestParam(defaultValue = "createdAt") String sort,
        
        @Parameter(description = "Sort direction (ASC or DESC)") 
        @RequestParam(defaultValue = "DESC") String direction
    ) {
        log.info("Listing forms - page: {}, size: {}, status: {}, formType: {}, search: {}", 
            page, size, status, formType, search);
        
        Sort sortObj = Sort.by(Sort.Direction.fromString(direction), sort);
        PageRequest pageable = PageRequest.of(page, size, sortObj);
        
        Page<FormSummaryDto> forms = formAdminService.listForms(status, formType, search, pageable);
        return ResponseEntity.ok(forms);
    }

    @GetMapping("/{formId}")
    @Operation(
        summary = "Get form details",
        description = "Retrieve complete form configuration including pages, fields, and routes"
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Successfully retrieved form details"),
        @ApiResponse(responseCode = "404", description = "Form not found"),
        @ApiResponse(responseCode = "401", description = "Unauthorized")
    })
    public ResponseEntity<FormDetailDto> getFormById(
        @Parameter(description = "Form ID") 
        @PathVariable Long formId,
        
        @Parameter(description = "Include page details") 
        @RequestParam(defaultValue = "true") boolean includePages,
        
        @Parameter(description = "Include field details") 
        @RequestParam(defaultValue = "true") boolean includeFields
    ) {
        log.info("Getting form details for ID: {}", formId);
        FormDetailDto form = formAdminService.getFormById(formId, includePages, includeFields);
        return ResponseEntity.ok(form);
    }

    @PostMapping
    @Operation(
        summary = "Create new form",
        description = "Create a new form definition in DRAFT status. Form type must be unique."
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "201", description = "Form created successfully"),
        @ApiResponse(responseCode = "400", description = "Invalid request or form type already exists"),
        @ApiResponse(responseCode = "401", description = "Unauthorized")
    })
    public ResponseEntity<FormDetailDto> createForm(
        @Parameter(description = "Form creation request") 
        @Valid @RequestBody CreateFormRequest request,
        
        @Parameter(description = "Username of admin creating the form") 
        @RequestHeader(value = "X-User-Name", defaultValue = "admin") String username
    ) {
        log.info("Creating form: {} by user: {}", request.getFormType(), username);
        FormDetailDto form = formAdminService.createForm(request, username);
        return ResponseEntity.status(HttpStatus.CREATED).body(form);
    }

    @PutMapping("/{formId}")
    @Operation(
        summary = "Update form",
        description = "Update form metadata such as name, description, and settings"
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Form updated successfully"),
        @ApiResponse(responseCode = "400", description = "Invalid request"),
        @ApiResponse(responseCode = "404", description = "Form not found")
    })
    public ResponseEntity<FormDetailDto> updateForm(
        @Parameter(description = "Form ID") 
        @PathVariable Long formId,
        
        @Parameter(description = "Form update request") 
        @Valid @RequestBody UpdateFormRequest request,
        
        @Parameter(description = "Username of admin updating the form") 
        @RequestHeader(value = "X-User-Name", defaultValue = "admin") String username
    ) {
        log.info("Updating form ID: {} by user: {}", formId, username);
        FormDetailDto form = formAdminService.updateForm(formId, request, username);
        return ResponseEntity.ok(form);
    }

    @DeleteMapping("/{formId}")
    @Operation(
        summary = "Delete form",
        description = "Soft delete (archive) or permanently delete a form. Published forms can only be permanently deleted."
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "204", description = "Form deleted successfully"),
        @ApiResponse(responseCode = "404", description = "Form not found"),
        @ApiResponse(responseCode = "409", description = "Cannot delete published form without permanent flag")
    })
    public ResponseEntity<Void> deleteForm(
        @Parameter(description = "Form ID") 
        @PathVariable Long formId,
        
        @Parameter(description = "Permanently delete (cannot be undone)") 
        @RequestParam(defaultValue = "false") boolean permanent,
        
        @Parameter(description = "Username of admin deleting the form") 
        @RequestHeader(value = "X-User-Name", defaultValue = "admin") String username
    ) {
        log.info("Deleting form ID: {} (permanent: {}) by user: {}", formId, permanent, username);
        formAdminService.deleteForm(formId, permanent, username);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{formId}/publish")
    @Operation(
        summary = "Publish form",
        description = "Publish form to make it available for runtime use. Creates a version snapshot automatically. Form must have at least one page with fields."
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Form published successfully"),
        @ApiResponse(responseCode = "400", description = "Form validation failed"),
        @ApiResponse(responseCode = "404", description = "Form not found")
    })
    public ResponseEntity<FormDetailDto> publishForm(
        @Parameter(description = "Form ID") 
        @PathVariable Long formId,
        
        @Parameter(description = "Publish request with version notes") 
        @RequestBody(required = false) PublishFormRequest request,
        
        @Parameter(description = "Username of admin publishing the form") 
        @RequestHeader(value = "X-User-Name", defaultValue = "admin") String username
    ) {
        log.info("Publishing form ID: {} by user: {}", formId, username);
        String versionNotes = request != null ? request.getVersionNotes() : null;
        FormDetailDto form = formAdminService.publishForm(formId, versionNotes, username);
        return ResponseEntity.ok(form);
    }

    @PostMapping("/{formId}/clone")
    @Operation(
        summary = "Clone form",
        description = "Create a complete copy of an existing form including all pages, fields, routes, and rules. New form will be in DRAFT status."
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "201", description = "Form cloned successfully"),
        @ApiResponse(responseCode = "400", description = "Invalid request or target form type already exists"),
        @ApiResponse(responseCode = "404", description = "Source form not found")
    })
    public ResponseEntity<FormDetailDto> cloneForm(
        @Parameter(description = "Source form ID to clone") 
        @PathVariable Long formId,
        
        @Parameter(description = "Clone request with new form details") 
        @Valid @RequestBody CloneFormRequest request,
        
        @Parameter(description = "Username of admin cloning the form") 
        @RequestHeader(value = "X-User-Name", defaultValue = "admin") String username
    ) {
        log.info("Cloning form ID: {} to new type: {} by user: {}", formId, request.getNewFormType(), username);
        FormDetailDto form = formAdminService.cloneForm(
            formId, 
            request.getNewFormType(), 
            request.getNewFormName(),
            request.isIncludeRoutes(),
            request.isIncludeRules(),
            username
        );
        return ResponseEntity.status(HttpStatus.CREATED).body(form);
    }

    // Page Management Endpoints

    @GetMapping("/{formId}/pages")
    @Operation(
        summary = "List form pages",
        description = "Get all pages for a form in sequence order"
    )
    public ResponseEntity<?> listPages(
        @PathVariable Long formId
    ) {
        log.info("Listing pages for form ID: {}", formId);
        return ResponseEntity.ok(formAdminService.listPages(formId));
    }

    @PostMapping("/{formId}/pages")
    @Operation(
        summary = "Add page to form",
        description = "Create a new page in the form. Page key must be unique within the form."
    )
    public ResponseEntity<?> createPage(
        @PathVariable Long formId,
        @Valid @RequestBody CreatePageRequest request,
        @RequestHeader(value = "X-User-Name", defaultValue = "admin") String username
    ) {
        log.info("Creating page for form ID: {} by user: {}", formId, username);
        return ResponseEntity.status(HttpStatus.CREATED)
            .body(formAdminService.createPage(formId, request, username));
    }

    @GetMapping("/{formId}/pages/{pageId}")
    @Operation(
        summary = "Get page details",
        description = "Retrieve page with all fields"
    )
    public ResponseEntity<?> getPageById(
        @PathVariable Long formId,
        @PathVariable Long pageId
    ) {
        log.info("Getting page details for page ID: {}", pageId);
        return ResponseEntity.ok(formAdminService.getPageById(pageId));
    }

    @PutMapping("/{formId}/pages/{pageId}")
    @Operation(
        summary = "Update page",
        description = "Update page metadata and configuration"
    )
    public ResponseEntity<?> updatePage(
        @PathVariable Long formId,
        @PathVariable Long pageId,
        @Valid @RequestBody UpdatePageRequest request,
        @RequestHeader(value = "X-User-Name", defaultValue = "admin") String username
    ) {
        log.info("Updating page ID: {} by user: {}", pageId, username);
        return ResponseEntity.ok(formAdminService.updatePage(pageId, request, username));
    }

    @DeleteMapping("/{formId}/pages/{pageId}")
    @Operation(
        summary = "Delete page",
        description = "Remove page from form"
    )
    public ResponseEntity<Void> deletePage(
        @PathVariable Long formId,
        @PathVariable Long pageId,
        @RequestHeader(value = "X-User-Name", defaultValue = "admin") String username
    ) {
        log.info("Deleting page ID: {} by user: {}", pageId, username);
        formAdminService.deletePage(pageId, username);
        return ResponseEntity.noContent().build();
    }

    // Field Management Endpoints

    @GetMapping("/pages/{pageId}/fields")
    @Operation(
        summary = "List page fields",
        description = "Get all fields for a page in display order"
    )
    public ResponseEntity<?> listFields(
        @PathVariable Long pageId
    ) {
        log.info("Listing fields for page ID: {}", pageId);
        return ResponseEntity.ok(formAdminService.listFields(pageId));
    }

    @PostMapping("/pages/{pageId}/fields")
    @Operation(
        summary = "Add field to page",
        description = "Create a new field with Formly configuration"
    )
    public ResponseEntity<?> createField(
        @PathVariable Long pageId,
        @Valid @RequestBody CreateFieldRequest request,
        @RequestHeader(value = "X-User-Name", defaultValue = "admin") String username
    ) {
        log.info("Creating field for page ID: {} by user: {}", pageId, username);
        return ResponseEntity.status(HttpStatus.CREATED)
            .body(formAdminService.createField(pageId, request, username));
    }

    @PutMapping("/pages/{pageId}/fields/{fieldId}")
    @Operation(
        summary = "Update field",
        description = "Update field configuration and Formly properties"
    )
    public ResponseEntity<?> updateField(
        @PathVariable Long pageId,
        @PathVariable Long fieldId,
        @Valid @RequestBody UpdateFieldRequest request,
        @RequestHeader(value = "X-User-Name", defaultValue = "admin") String username
    ) {
        log.info("Updating field ID: {} by user: {}", fieldId, username);
        return ResponseEntity.ok(formAdminService.updateField(fieldId, request, username));
    }

    @DeleteMapping("/pages/{pageId}/fields/{fieldId}")
    @Operation(
        summary = "Delete field",
        description = "Remove field from page"
    )
    public ResponseEntity<Void> deleteField(
        @PathVariable Long pageId,
        @PathVariable Long fieldId,
        @RequestHeader(value = "X-User-Name", defaultValue = "admin") String username
    ) {
        log.info("Deleting field ID: {} by user: {}", fieldId, username);
        formAdminService.deleteField(fieldId, username);
        return ResponseEntity.noContent().build();
    }
}
