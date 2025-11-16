package com.fintech.demo.formconfig.service;

import com.fintech.demo.formconfig.dto.*;
import com.fintech.demo.formconfig.model.*;
import com.fintech.demo.formconfig.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional(readOnly = true)
public class FormRuntimeService {
    
    private final FormDefinitionRepository formDefinitionRepository;
    private final FormPageRepository formPageRepository;
    private final FormFieldRepository formFieldRepository;
    private final FormRouteRepository formRouteRepository;
    private final ConditionalRuleRepository conditionalRuleRepository;
    private final ConditionalLogicEngine conditionalLogicEngine;
    
    /**
     * Get runtime configuration for a form - used by frontend to render forms
     */
    public FormRuntimeDto getFormRuntime(String formType, String productCode) {
        log.info("Fetching runtime configuration for form: {}, product: {}", formType, productCode);
        
        FormDefinition formDef = formDefinitionRepository.findByFormType(formType)
                .orElseThrow(() -> new RuntimeException("Form not found: " + formType));
        
        if (formDef.getStatus() != FormDefinition.FormStatus.PUBLISHED) {
            throw new RuntimeException("Form is not published: " + formType);
        }
        
        // Build runtime DTO
        FormRuntimeDto runtime = FormRuntimeDto.builder()
                .formType(formDef.getFormType())
                .formName(formDef.getFormName())
                .description(formDef.getDescription())
                .isMultiPage(formDef.getIsMultiPage())
                .version(formDef.getVersion())
                .model(new HashMap<>())
                .options(new HashMap<>())
                .build();
        
        // Load pages with fields
        List<FormPage> pages = formPageRepository.findByFormDefinitionIdOrderBySequenceOrderAsc(formDef.getId());
        runtime.setPages(pages.stream()
                .map(this::convertPageToDto)
                .collect(Collectors.toList()));
        
        // Load routes
        List<FormRoute> routes = formRouteRepository.findByFormDefinitionId(formDef.getId());
        runtime.setRoutes(routes.stream()
                .map(this::convertRouteToDto)
                .collect(Collectors.toList()));
        
        // Load active conditional rules
        List<ConditionalRule> rules = conditionalRuleRepository.findActiveRulesByFormDefinition(formDef.getId());
        runtime.setRules(rules.stream()
                .map(this::convertRuleToDto)
                .collect(Collectors.toList()));
        
        log.info("Form runtime loaded: {} pages, {} routes, {} rules", 
                runtime.getPages().size(), runtime.getRoutes().size(), runtime.getRules().size());
        
        return runtime;
    }
    
    /**
     * Get next page based on current page and user data
     */
    public String getNextPage(String formType, String currentPageKey, Map<String, Object> formData) {
        log.info("Calculating next page from: {} for form: {}", currentPageKey, formType);
        
        FormDefinition formDef = formDefinitionRepository.findByFormType(formType)
                .orElseThrow(() -> new RuntimeException("Form not found: " + formType));
        
        FormPage currentPage = formPageRepository.findByFormDefinitionIdAndPageKey(formDef.getId(), currentPageKey)
                .orElseThrow(() -> new RuntimeException("Page not found: " + currentPageKey));
        
        // Get all routes from this page
        List<FormRoute> routes = formRouteRepository.findByFromPageIdOrderByPriorityDesc(currentPage.getId());
        
        // Evaluate conditional routes first (ordered by priority)
        for (FormRoute route : routes) {
            if (route.getRouteType() == FormRoute.RouteType.CONDITIONAL) {
                // Find conditional rules for this route
                List<ConditionalRule> routeRules = conditionalRuleRepository
                        .findByTargetTypeAndTargetId(ConditionalRule.TargetType.ROUTE, route.getId());
                
                boolean allConditionsMet = routeRules.stream()
                        .allMatch(rule -> conditionalLogicEngine.evaluateRule(rule, formData));
                
                if (allConditionsMet) {
                    return route.getToPage().getPageKey();
                }
            }
        }
        
        // If no conditional route matched, find default NEXT route
        Optional<FormRoute> defaultRoute = routes.stream()
                .filter(r -> r.getRouteType() == FormRoute.RouteType.NEXT && r.getIsDefault())
                .findFirst();
        
        if (defaultRoute.isPresent()) {
            return defaultRoute.get().getToPage().getPageKey();
        }
        
        // Fallback: get next page by sequence
        List<FormPage> allPages = formPageRepository.findByFormDefinitionIdOrderBySequenceOrderAsc(formDef.getId());
        int currentIndex = -1;
        for (int i = 0; i < allPages.size(); i++) {
            if (allPages.get(i).getPageKey().equals(currentPageKey)) {
                currentIndex = i;
                break;
            }
        }
        
        if (currentIndex >= 0 && currentIndex < allPages.size() - 1) {
            return allPages.get(currentIndex + 1).getPageKey();
        }
        
        return null; // Last page
    }
    
    /**
     * Evaluate field visibility based on form data
     */
    public Map<String, Boolean> evaluateFieldVisibility(String formType, String pageKey, Map<String, Object> formData) {
        FormDefinition formDef = formDefinitionRepository.findByFormType(formType)
                .orElseThrow(() -> new RuntimeException("Form not found: " + formType));
        
        FormPage page = formPageRepository.findByFormDefinitionIdAndPageKey(formDef.getId(), pageKey)
                .orElseThrow(() -> new RuntimeException("Page not found: " + pageKey));
        
        Map<String, Boolean> visibility = new HashMap<>();
        
        // Get all fields on this page
        List<FormField> fields = formFieldRepository.findByPageIdOrderBySequenceOrderAsc(page.getId());
        
        for (FormField field : fields) {
            // Get rules for this field
            List<ConditionalRule> fieldRules = conditionalRuleRepository
                    .findByTargetTypeAndTargetId(ConditionalRule.TargetType.FIELD, field.getId());
            
            boolean isVisible = true;
            
            for (ConditionalRule rule : fieldRules) {
                if (!rule.getIsActive()) continue;
                
                boolean conditionMet = conditionalLogicEngine.evaluateRule(rule, formData);
                
                if (rule.getAction() == ConditionalRule.RuleAction.SHOW) {
                    isVisible = conditionMet;
                } else if (rule.getAction() == ConditionalRule.RuleAction.HIDE) {
                    isVisible = !conditionMet;
                }
            }
            
            visibility.put(field.getFieldKey(), isVisible);
        }
        
        return visibility;
    }
    
    private PageRuntimeDto convertPageToDto(FormPage page) {
        List<FormField> fields = formFieldRepository.findByPageIdOrderBySequenceOrderAsc(page.getId());
        
        return PageRuntimeDto.builder()
                .id(page.getId())
                .pageKey(page.getPageKey())
                .pageTitle(page.getPageTitle())
                .pageSubtitle(page.getPageSubtitle())
                .sequenceOrder(page.getSequenceOrder())
                .isOptional(page.getIsOptional())
                .icon(page.getIcon())
                .fields(fields.stream().map(this::convertFieldToDto).collect(Collectors.toList()))
                .build();
    }
    
    private FieldDto convertFieldToDto(FormField field) {
        return FieldDto.builder()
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
    
    private RouteDto convertRouteToDto(FormRoute route) {
        return RouteDto.builder()
                .id(route.getId())
                .fromPageKey(route.getFromPage() != null ? route.getFromPage().getPageKey() : null)
                .toPageKey(route.getToPage().getPageKey())
                .routeType(route.getRouteType().name())
                .priority(route.getPriority())
                .isDefault(route.getIsDefault())
                .build();
    }
    
    private RuleDto convertRuleToDto(ConditionalRule rule) {
        return RuleDto.builder()
                .id(rule.getId())
                .ruleName(rule.getRuleName())
                .ruleType(rule.getRuleType().name())
                .targetType(rule.getTargetType().name())
                .targetId(rule.getTargetId())
                .conditionField(rule.getConditionField())
                .conditionOperator(rule.getConditionOperator().name())
                .conditionValue(rule.getConditionValue())
                .action(rule.getAction().name())
                .isActive(rule.getIsActive())
                .build();
    }
}
