package com.fintech.demo.formconfig.controller;

import com.fintech.demo.formconfig.dto.FormRuntimeDto;
import com.fintech.demo.formconfig.service.FormRuntimeService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/forms")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Form Runtime API", description = "APIs for frontend to fetch and render forms")
public class FormRuntimeController {
    
    private final FormRuntimeService formRuntimeService;
    
    @Operation(summary = "Get form configuration for rendering", 
               description = "Returns complete form configuration including pages, fields, routes, and rules")
    @GetMapping("/{formType}/runtime")
    public ResponseEntity<FormRuntimeDto> getFormRuntime(
            @PathVariable String formType,
            @RequestParam(required = false) String productCode) {
        
        log.info("GET /api/forms/{}/runtime | Product: {}", formType, productCode);
        FormRuntimeDto runtime = formRuntimeService.getFormRuntime(formType, productCode);
        return ResponseEntity.ok(runtime);
    }
    
    @Operation(summary = "Get next page based on current page and user input",
               description = "Evaluates conditional routes and returns next page key")
    @PostMapping("/{formType}/next-page")
    public ResponseEntity<Map<String, String>> getNextPage(
            @PathVariable String formType,
            @RequestParam String currentPage,
            @RequestBody Map<String, Object> formData) {
        
        log.info("POST /api/forms/{}/next-page | Current: {}", formType, currentPage);
        String nextPage = formRuntimeService.getNextPage(formType, currentPage, formData);
        return ResponseEntity.ok(Map.of("nextPage", nextPage != null ? nextPage : ""));
    }
    
    @Operation(summary = "Evaluate field visibility",
               description = "Returns visibility status for all fields on a page based on conditional rules")
    @PostMapping("/{formType}/evaluate-visibility")
    public ResponseEntity<Map<String, Boolean>> evaluateFieldVisibility(
            @PathVariable String formType,
            @RequestParam String pageKey,
            @RequestBody Map<String, Object> formData) {
        
        log.info("POST /api/forms/{}/evaluate-visibility | Page: {}", formType, pageKey);
        Map<String, Boolean> visibility = formRuntimeService.evaluateFieldVisibility(formType, pageKey, formData);
        return ResponseEntity.ok(visibility);
    }
    
    @Operation(summary = "Health check")
    @GetMapping("/health")
    public ResponseEntity<Map<String, String>> health() {
        return ResponseEntity.ok(Map.of("status", "UP", "service", "form-config-service"));
    }
}
