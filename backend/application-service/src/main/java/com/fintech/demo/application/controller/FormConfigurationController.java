package com.fintech.demo.application.controller;

import com.fintech.demo.application.model.FormConfiguration;
import com.fintech.demo.application.service.FormConfigurationService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * REST controller for form configuration endpoints
 */
@RestController
@RequestMapping("/api/forms")
@CrossOrigin(origins = "*")
public class FormConfigurationController {
    
    private static final Logger logger = LoggerFactory.getLogger(FormConfigurationController.class);
    private final FormConfigurationService formConfigurationService;
    
    public FormConfigurationController(FormConfigurationService formConfigurationService) {
        this.formConfigurationService = formConfigurationService;
    }
    
    /**
     * Get form configuration by type
     */
    @GetMapping("/{formType}")
    public ResponseEntity<FormConfiguration> getFormConfiguration(@PathVariable String formType) {
        logger.info("Fetching form configuration for: {}", formType);
        
        FormConfiguration config = formConfigurationService.getFormConfiguration(formType);
        
        if (config == null) {
            return ResponseEntity.notFound().build();
        }
        
        return ResponseEntity.ok(config);
    }
    
    /**
     * Get all form configurations
     */
    @GetMapping
    public ResponseEntity<Map<String, FormConfiguration>> getAllFormConfigurations() {
        logger.info("Fetching all form configurations");
        return ResponseEntity.ok(formConfigurationService.getAllFormConfigurations());
    }
    
    /**
     * Reload form configurations (for admin use)
     */
    @PostMapping("/reload")
    public ResponseEntity<String> reloadConfigurations() {
        logger.info("Reloading all form configurations");
        formConfigurationService.reloadAllConfigurations();
        return ResponseEntity.ok("Form configurations reloaded successfully");
    }
    
    /**
     * Reload specific form configuration (for admin use)
     */
    @PostMapping("/reload/{formType}")
    public ResponseEntity<String> reloadConfiguration(@PathVariable String formType) {
        logger.info("Reloading form configuration for: {}", formType);
        formConfigurationService.reloadConfiguration(formType);
        return ResponseEntity.ok("Form configuration reloaded: " + formType);
    }
}
