package com.fintech.demo.formconfig.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fintech.demo.formconfig.dto.admin.*;
import com.fintech.demo.formconfig.model.*;
import com.fintech.demo.formconfig.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class FormAdminService {

    private final FormDefinitionRepository formRepository;
    private final FormPageRepository pageRepository;
    private final FormFieldRepository fieldRepository;
    private final FormRouteRepository routeRepository;
    private final ConditionalRuleRepository ruleRepository;
    private final FormVersionRepository versionRepository;
    private final FormAuditLogRepository auditLogRepository;
    private final ObjectMapper objectMapper;

    // ========================================
    // FORM MANAGEMENT
    // ========================================

    @Transactional
    public FormDetailDto createForm(CreateFormRequest request, String username) {
        log.info("Creating new form: {} by user: {}", request.getFormType(), username);

        if (formRepository.existsByFormType(request.getFormType())) {
            throw new IllegalArgumentException("Form type already exists: " + request.getFormType());
        }

        FormDefinition form = FormDefinition.builder()
            .formType(request.getFormType())
            .formName(request.getFormName())
            .description(request.getDescription())
            .applicationType(request.getCategory())
            .isMultiPage(request.getIsMultiPage())
            .status(FormDefinition.FormStatus.DRAFT)
            .version(1)
            .createdBy(username)
            .createdAt(LocalDateTime.now())
            .build();

        form = formRepository.save(form);
        logAudit(form.getId(), "FORM_CREATED", username, "Created form: " + request.getFormName());

        return mapToFormDetailDto(form, true, true);
    }

    @Transactional(readOnly = true)
    public Page<FormSummaryDto> listForms(String status, String formType, String search, Pageable pageable) {
        log.info("Listing forms with filters - status: {}, formType: {}, search: {}", status, formType, search);

        List<FormDefinition> allForms = formRepository.findAll();
        
        // Apply filters
        List<FormDefinition> filteredForms = allForms.stream()
            .filter(form -> status == null || form.getStatus().name().equals(status))
            .filter(form -> formType == null || form.getFormType().contains(formType))
            .filter(form -> search == null || 
                form.getFormName().toLowerCase().contains(search.toLowerCase()) ||
                (form.getDescription() != null && form.getDescription().toLowerCase().contains(search.toLowerCase())))
            .collect(Collectors.toList());

        // Convert to DTOs
        List<FormSummaryDto> dtos = filteredForms.stream()
            .map(this::mapToFormSummaryDto)
            .collect(Collectors.toList());

        // Apply pagination
        int start = (int) pageable.getOffset();
        int end = Math.min((start + pageable.getPageSize()), dtos.size());
        List<FormSummaryDto> pageContent = dtos.subList(start, end);

        return new PageImpl<>(pageContent, pageable, dtos.size());
    }

    @Transactional(readOnly = true)
    public FormDetailDto getFormById(Long formId, boolean includePages, boolean includeFields) {
        log.info("Getting form details for ID: {}", formId);

        FormDefinition form = formRepository.findById(formId)
            .orElseThrow(() -> new IllegalArgumentException("Form not found with ID: " + formId));

        return mapToFormDetailDto(form, includePages, includeFields);
    }

    @Transactional
    public FormDetailDto updateForm(Long formId, UpdateFormRequest request, String username) {
        log.info("Updating form ID: {} by user: {}", formId, username);

        FormDefinition form = formRepository.findById(formId)
            .orElseThrow(() -> new IllegalArgumentException("Form not found with ID: " + formId));

        if (request.getFormName() != null) {
            form.setFormName(request.getFormName());
        }
        if (request.getDescription() != null) {
            form.setDescription(request.getDescription());
        }
        form.setUpdatedBy(username);
        form.setUpdatedAt(LocalDateTime.now());

        form = formRepository.save(form);
        logAudit(form.getId(), "FORM_UPDATED", username, "Updated form: " + form.getFormName());

        return mapToFormDetailDto(form, true, true);
    }

    @Transactional
    public void deleteForm(Long formId, boolean permanent, String username) {
        log.info("Deleting form ID: {} (permanent: {}) by user: {}", formId, permanent, username);

        FormDefinition form = formRepository.findById(formId)
            .orElseThrow(() -> new IllegalArgumentException("Form not found with ID: " + formId));

        if (form.getStatus() == FormDefinition.FormStatus.PUBLISHED && !permanent) {
            throw new IllegalStateException("Cannot delete published form. Archive it first or use permanent delete.");
        }

        if (permanent) {
            formRepository.delete(form);
            logAudit(formId, "FORM_DELETED_PERMANENTLY", username, "Permanently deleted form: " + form.getFormName());
        } else {
            form.setStatus(FormDefinition.FormStatus.ARCHIVED);
            form.setUpdatedBy(username);
            formRepository.save(form);
            logAudit(formId, "FORM_ARCHIVED", username, "Archived form: " + form.getFormName());
        }
    }

    @Transactional
    public FormDetailDto publishForm(Long formId, String versionNotes, String username) {
        log.info("Publishing form ID: {} by user: {}", formId, username);

        FormDefinition form = formRepository.findById(formId)
            .orElseThrow(() -> new IllegalArgumentException("Form not found with ID: " + formId));

        // Validate form before publishing
        validateForm(form);

        form.setStatus(FormDefinition.FormStatus.PUBLISHED);
        form.setVersion(form.getVersion() + 1);
        form.setUpdatedBy(username);
        form = formRepository.save(form);

        // Create version snapshot
        createVersionSnapshot(form, versionNotes, username);
        logAudit(form.getId(), "FORM_PUBLISHED", username, "Published form version " + form.getVersion());

        return mapToFormDetailDto(form, true, true);
    }

    @Transactional
    public FormDetailDto cloneForm(Long formId, String newFormType, String newFormName,
                                    boolean includeRoutes, boolean includeRules, String username) {
        log.info("Cloning form ID: {} to new type: {} by user: {}", formId, newFormType, username);

        FormDefinition sourceForm = formRepository.findById(formId)
            .orElseThrow(() -> new IllegalArgumentException("Form not found with ID: " + formId));

        if (formRepository.existsByFormType(newFormType)) {
            throw new IllegalArgumentException("Form type already exists: " + newFormType);
        }

        // Clone form definition
        FormDefinition newForm = FormDefinition.builder()
            .formType(newFormType)
            .formName(newFormName != null ? newFormName : sourceForm.getFormName() + " (Copy)")
            .description(sourceForm.getDescription())
            .applicationType(sourceForm.getApplicationType())
            .productCode(sourceForm.getProductCode())
            .isMultiPage(sourceForm.getIsMultiPage())
            .status(FormDefinition.FormStatus.DRAFT)
            .version(1)
            .createdBy(username)
            .build();

        newForm = formRepository.save(newForm);

        // Clone pages and fields
        List<FormPage> sourcePages = pageRepository.findByFormDefinitionIdOrderBySequenceOrderAsc(formId);
        Map<Long, Long> pageIdMapping = new HashMap<>();

        for (FormPage sourcePage : sourcePages) {
            FormPage newPage = FormPage.builder()
                .formDefinition(newForm)
                .pageKey(sourcePage.getPageKey())
                .pageTitle(sourcePage.getPageTitle())
                .pageSubtitle(sourcePage.getPageSubtitle())
                .sequenceOrder(sourcePage.getSequenceOrder())
                .isOptional(sourcePage.getIsOptional())
                .icon(sourcePage.getIcon())
                .build();

            newPage = pageRepository.save(newPage);
            pageIdMapping.put(sourcePage.getId(), newPage.getId());

            // Clone fields
            List<FormField> sourceFields = fieldRepository.findByPageIdOrderBySequenceOrderAsc(sourcePage.getId());
            for (FormField sourceField : sourceFields) {
                FormField newField = FormField.builder()
                    .page(newPage)
                    .fieldKey(sourceField.getFieldKey())
                    .label(sourceField.getLabel())
                    .fieldType(sourceField.getFieldType())
                    .fieldGroup(sourceField.getFieldGroup())
                    .defaultValue(sourceField.getDefaultValue())
                    .placeholder(sourceField.getPlaceholder())
                    .helpText(sourceField.getHelpText())
                    .sequenceOrder(sourceField.getSequenceOrder())
                    .required(sourceField.getRequired())
                    .readonly(sourceField.getReadonly())
                    .validationRules(sourceField.getValidationRules())
                    .fieldOptions(sourceField.getFieldOptions())
                    .props(sourceField.getProps())
                    .columnWidth(sourceField.getColumnWidth())
                    .build();

                fieldRepository.save(newField);
            }
        }

        logAudit(newForm.getId(), "FORM_CLONED", username, "Cloned from form ID: " + formId);

        return mapToFormDetailDto(newForm, true, true);
    }

    // ========================================
    // PAGE MANAGEMENT
    // ========================================

    @Transactional(readOnly = true)
    public List<Map<String, Object>> listPages(Long formId) {
        List<FormPage> pages = pageRepository.findByFormDefinitionIdOrderBySequenceOrderAsc(formId);
        return pages.stream().map(this::mapPageToSimpleDto).collect(Collectors.toList());
    }

    @Transactional
    public Map<String, Object> createPage(Long formId, CreatePageRequest request, String username) {
        FormDefinition form = formRepository.findById(formId)
            .orElseThrow(() -> new IllegalArgumentException("Form not found with ID: " + formId));

        FormPage page = FormPage.builder()
            .formDefinition(form)
            .pageKey(request.getPageKey())
            .pageTitle(request.getPageTitle())
            .pageSubtitle(request.getPageDescription())
            .sequenceOrder(request.getSequence())
            .isOptional(request.getIsConditional())
            .build();

        page = pageRepository.save(page);
        logAudit(formId, "PAGE_CREATED", username, "Created page: " + request.getPageTitle());

        return mapPageToSimpleDto(page);
    }

    @Transactional(readOnly = true)
    public Map<String, Object> getPageById(Long pageId) {
        FormPage page = pageRepository.findById(pageId)
            .orElseThrow(() -> new IllegalArgumentException("Page not found with ID: " + pageId));
        return mapPageToDetailDto(page);
    }

    @Transactional
    public Map<String, Object> updatePage(Long pageId, UpdatePageRequest request, String username) {
        FormPage page = pageRepository.findById(pageId)
            .orElseThrow(() -> new IllegalArgumentException("Page not found with ID: " + pageId));

        if (request.getPageTitle() != null) {
            page.setPageTitle(request.getPageTitle());
        }
        if (request.getPageDescription() != null) {
            page.setPageSubtitle(request.getPageDescription());
        }
        if (request.getSequence() != null) {
            page.setSequenceOrder(request.getSequence());
        }
        if (request.getIsConditional() != null) {
            page.setIsOptional(request.getIsConditional());
        }

        page = pageRepository.save(page);
        logAudit(page.getFormDefinition().getId(), "PAGE_UPDATED", username, "Updated page: " + page.getPageTitle());

        return mapPageToSimpleDto(page);
    }

    @Transactional
    public void deletePage(Long pageId, String username) {
        FormPage page = pageRepository.findById(pageId)
            .orElseThrow(() -> new IllegalArgumentException("Page not found with ID: " + pageId));

        Long formId = page.getFormDefinition().getId();
        pageRepository.delete(page);
        logAudit(formId, "PAGE_DELETED", username, "Deleted page: " + page.getPageTitle());
    }

    // ========================================
    // FIELD MANAGEMENT
    // ========================================

    @Transactional(readOnly = true)
    public List<Map<String, Object>> listFields(Long pageId) {
        List<FormField> fields = fieldRepository.findByPageIdOrderBySequenceOrderAsc(pageId);
        return fields.stream().map(this::mapFieldToSimpleDto).collect(Collectors.toList());
    }

    @Transactional
    public Map<String, Object> createField(Long pageId, CreateFieldRequest request, String username) {
        FormPage page = pageRepository.findById(pageId)
            .orElseThrow(() -> new IllegalArgumentException("Page not found with ID: " + pageId));

        FormField field = FormField.builder()
            .page(page)
            .fieldKey(request.getFieldKey())
            .label(request.getFieldLabel())
            .fieldType(request.getFieldType())
            .defaultValue(request.getDefaultValue())
            .placeholder(request.getPlaceholder())
            .helpText(request.getHelpText())
            .sequenceOrder(request.getDisplayOrder() != null ? request.getDisplayOrder() : 0)
            .required(request.getIsRequired())
            .validationRules(request.getValidationRules())
            .fieldOptions(request.getFieldOptions())
            .props(combineTemplateOptionsAndExpressions(request.getTemplateOptions(), request.getExpressionProperties()))
            .build();

        field = fieldRepository.save(field);
        logAudit(page.getFormDefinition().getId(), "FIELD_CREATED", username, "Created field: " + request.getFieldLabel());

        return mapFieldToSimpleDto(field);
    }

    @Transactional
    public Map<String, Object> updateField(Long fieldId, UpdateFieldRequest request, String username) {
        FormField field = fieldRepository.findById(fieldId)
            .orElseThrow(() -> new IllegalArgumentException("Field not found with ID: " + fieldId));

        if (request.getFieldLabel() != null) {
            field.setLabel(request.getFieldLabel());
        }
        if (request.getDisplayOrder() != null) {
            field.setSequenceOrder(request.getDisplayOrder());
        }
        if (request.getIsRequired() != null) {
            field.setRequired(request.getIsRequired());
        }
        if (request.getDefaultValue() != null) {
            field.setDefaultValue(request.getDefaultValue());
        }
        if (request.getPlaceholder() != null) {
            field.setPlaceholder(request.getPlaceholder());
        }
        if (request.getHelpText() != null) {
            field.setHelpText(request.getHelpText());
        }
        if (request.getValidationRules() != null) {
            field.setValidationRules(request.getValidationRules());
        }
        if (request.getFieldOptions() != null) {
            field.setFieldOptions(request.getFieldOptions());
        }
        if (request.getTemplateOptions() != null || request.getExpressionProperties() != null) {
            field.setProps(combineTemplateOptionsAndExpressions(request.getTemplateOptions(), request.getExpressionProperties()));
        }

        field = fieldRepository.save(field);
        logAudit(field.getPage().getFormDefinition().getId(), "FIELD_UPDATED", username, "Updated field: " + field.getLabel());

        return mapFieldToSimpleDto(field);
    }

    @Transactional
    public void deleteField(Long fieldId, String username) {
        FormField field = fieldRepository.findById(fieldId)
            .orElseThrow(() -> new IllegalArgumentException("Field not found with ID: " + fieldId));

        Long formId = field.getPage().getFormDefinition().getId();
        fieldRepository.delete(field);
        logAudit(formId, "FIELD_DELETED", username, "Deleted field: " + field.getLabel());
    }

    // ========================================
    // HELPER METHODS
    // ========================================

    private void validateForm(FormDefinition form) {
        List<FormPage> pages = pageRepository.findByFormDefinitionIdOrderBySequenceOrderAsc(form.getId());

        if (pages.isEmpty()) {
            throw new IllegalStateException("Cannot publish form without pages");
        }

        for (FormPage page : pages) {
            List<FormField> fields = fieldRepository.findByPageIdOrderBySequenceOrderAsc(page.getId());
            if (fields.isEmpty()) {
                throw new IllegalStateException("Cannot publish form with empty page: " + page.getPageKey());
            }
        }
    }

    private void createVersionSnapshot(FormDefinition form, String versionNotes, String username) {
        FormVersion version = FormVersion.builder()
            .formDefinition(form)
            .versionNumber(form.getVersion())
            .configuration(captureFormSnapshot(form))
            .changeSummary(versionNotes != null ? versionNotes : "Version " + form.getVersion())
            .publishedAt(LocalDateTime.now())
            .isActive(true)
            .createdBy(username)
            .createdAt(LocalDateTime.now())
            .build();
        versionRepository.save(version);
    }

    private Map<String, Object> captureFormSnapshot(FormDefinition form) {
        Map<String, Object> snapshot = new HashMap<>();
        snapshot.put("formId", form.getId());
        snapshot.put("formType", form.getFormType());
        snapshot.put("formName", form.getFormName());
        snapshot.put("version", form.getVersion());
        snapshot.put("timestamp", LocalDateTime.now().toString());
        return snapshot;
    }

    private void logAudit(Long formId, String action, String performedBy, String description) {
        FormDefinition form = formRepository.findById(formId).orElse(null);
        
        Map<String, Object> changes = new HashMap<>();
        changes.put("description", description);
        changes.put("timestamp", LocalDateTime.now().toString());
        
        FormAuditLog auditLog = FormAuditLog.builder()
            .formDefinition(form)
            .action(action)
            .entityType("FORM")
            .entityId(formId)
            .changes(changes)
            .performedBy(performedBy)
            .performedAt(LocalDateTime.now())
            .build();
        auditLogRepository.save(auditLog);
    }

    private FormSummaryDto mapToFormSummaryDto(FormDefinition form) {
        int pageCount = pageRepository.findByFormDefinitionIdOrderBySequenceOrderAsc(form.getId()).size();

        return FormSummaryDto.builder()
            .id(form.getId())
            .formType(form.getFormType())
            .formName(form.getFormName())
            .description(form.getDescription())
            .status(form.getStatus())
            .version(form.getVersion())
            .pageCount(pageCount)
            .fieldCount(0) // Calculate if needed
            .createdBy(form.getCreatedBy())
            .createdAt(form.getCreatedAt())
            .lastModifiedAt(form.getUpdatedAt())
            .build();
    }

    private FormDetailDto mapToFormDetailDto(FormDefinition form, boolean includePages, boolean includeFields) {
        FormDetailDto.FormDetailDtoBuilder builder = FormDetailDto.builder()
            .id(form.getId())
            .formType(form.getFormType())
            .formName(form.getFormName())
            .description(form.getDescription())
            .status(form.getStatus())
            .version(form.getVersion())
            .isMultiPage(form.getIsMultiPage())
            .allowSaveProgress(true)
            .requiresAuthentication(true)
            .metadata(new HashMap<>())
            .createdBy(form.getCreatedBy())
            .createdAt(form.getCreatedAt())
            .lastModifiedBy(form.getUpdatedBy())
            .lastModifiedAt(form.getUpdatedAt());

        if (includePages) {
            List<FormPage> pages = pageRepository.findByFormDefinitionIdOrderBySequenceOrderAsc(form.getId());
            builder.pages(pages.stream()
                .map(page -> mapPageToRuntimeDto(page, includeFields))
                .collect(Collectors.toList()));
        }

        return builder.build();
    }

    private com.fintech.demo.formconfig.dto.PageRuntimeDto mapPageToRuntimeDto(FormPage page, boolean includeFields) {
        com.fintech.demo.formconfig.dto.PageRuntimeDto.PageRuntimeDtoBuilder builder = 
            com.fintech.demo.formconfig.dto.PageRuntimeDto.builder()
                .id(page.getId())
                .pageKey(page.getPageKey())
                .pageTitle(page.getPageTitle())
                .pageSubtitle(page.getPageSubtitle())
                .sequenceOrder(page.getSequenceOrder())
                .isOptional(page.getIsOptional())
                .icon(page.getIcon());

        if (includeFields) {
            List<FormField> fields = fieldRepository.findByPageIdOrderBySequenceOrderAsc(page.getId());
            builder.fields(fields.stream()
                .map(this::mapFieldToDto)
                .collect(Collectors.toList()));
        }

        return builder.build();
    }

    private com.fintech.demo.formconfig.dto.FieldDto mapFieldToDto(FormField field) {
        return com.fintech.demo.formconfig.dto.FieldDto.builder()
            .id(field.getId())
            .fieldKey(field.getFieldKey())
            .fieldType(field.getFieldType())
            .label(field.getLabel())
            .placeholder(field.getPlaceholder())
            .defaultValue(field.getDefaultValue())
            .helpText(field.getHelpText())
            .sequenceOrder(field.getSequenceOrder())
            .required(field.getRequired())
            .readonly(field.getReadonly())
            .fieldGroup(field.getFieldGroup())
            .columnWidth(field.getColumnWidth())
            .validationRules(field.getValidationRules())
            .fieldOptions(field.getFieldOptions())
            .props(field.getProps())
            .build();
    }

    private Map<String, Object> mapPageToSimpleDto(FormPage page) {
        Map<String, Object> dto = new HashMap<>();
        dto.put("id", page.getId());
        dto.put("pageKey", page.getPageKey());
        dto.put("pageTitle", page.getPageTitle());
        dto.put("pageDescription", page.getPageSubtitle());
        dto.put("sequence", page.getSequenceOrder());
        dto.put("isOptional", page.getIsOptional());
        return dto;
    }

    private Map<String, Object> mapPageToDetailDto(FormPage page) {
        Map<String, Object> dto = mapPageToSimpleDto(page);
        List<FormField> fields = fieldRepository.findByPageIdOrderBySequenceOrderAsc(page.getId());
        dto.put("fields", fields.stream().map(this::mapFieldToSimpleDto).collect(Collectors.toList()));
        return dto;
    }

    private Map<String, Object> mapFieldToSimpleDto(FormField field) {
        Map<String, Object> dto = new HashMap<>();
        dto.put("id", field.getId());
        dto.put("fieldKey", field.getFieldKey());
        dto.put("label", field.getLabel());
        dto.put("fieldType", field.getFieldType());
        dto.put("displayOrder", field.getSequenceOrder());
        dto.put("required", field.getRequired());
        dto.put("readonly", field.getReadonly());
        dto.put("placeholder", field.getPlaceholder());
        dto.put("helpText", field.getHelpText());
        dto.put("defaultValue", field.getDefaultValue());
        dto.put("validationRules", field.getValidationRules());
        dto.put("fieldOptions", field.getFieldOptions());
        dto.put("props", field.getProps());
        dto.put("columnWidth", field.getColumnWidth());
        return dto;
    }
    
    private Map<String, Object> combineTemplateOptionsAndExpressions(Map<String, Object> templateOptions, Map<String, Object> expressionProperties) {
        Map<String, Object> combined = new HashMap<>();
        if (templateOptions != null) {
            combined.putAll(templateOptions);
        }
        if (expressionProperties != null) {
            combined.put("expressionProperties", expressionProperties);
        }
        return combined;
    }
}
