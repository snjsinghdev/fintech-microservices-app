package com.fintech.demo.application.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fintech.demo.application.model.FormConfiguration;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

/**
 * Service to provide Formly form configurations for dynamic UI generation
 */
@Service
public class FormConfigurationService {
    
    private static final Logger logger = LoggerFactory.getLogger(FormConfigurationService.class);
    private final ObjectMapper objectMapper;
    private final Map<String, FormConfiguration> configCache = new HashMap<>();
    
    public FormConfigurationService(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
        loadFormConfigurations();
    }
    
    /**
     * Load all form configurations on startup
     */
    private void loadFormConfigurations() {
        try {
            loadConfiguration("account-opening");
            loadConfiguration("credit-card");
            loadConfiguration("vehicle-loan");
            loadConfiguration("personal-loan");
            loadConfiguration("home-equity");
            logger.info("Successfully loaded {} form configurations", configCache.size());
        } catch (Exception e) {
            logger.error("Error loading form configurations", e);
        }
    }
    
    /**
     * Load a single form configuration from JSON file
     */
    private void loadConfiguration(String formType) {
        try {
            ClassPathResource resource = new ClassPathResource("forms/" + formType + "-form.json");
            
            if (!resource.exists()) {
                logger.warn("Form configuration not found: {}", formType);
                return;
            }
            
            String jsonContent;
            try (InputStream inputStream = resource.getInputStream()) {
                jsonContent = new String(inputStream.readAllBytes(), StandardCharsets.UTF_8);
            }
            
            FormConfiguration config = objectMapper.readValue(jsonContent, FormConfiguration.class);
            configCache.put(formType, config);
            logger.info("Loaded form configuration: {}", formType);
            
        } catch (IOException e) {
            logger.error("Error loading form configuration for: {}", formType, e);
        }
    }
    
    /**
     * Get form configuration by type
     */
    public FormConfiguration getFormConfiguration(String formType) {
        return configCache.get(formType);
    }
    
    /**
     * Get all available form types
     */
    public Map<String, FormConfiguration> getAllFormConfigurations() {
        return new HashMap<>(configCache);
    }
    
    /**
     * Reload a specific form configuration
     */
    public void reloadConfiguration(String formType) {
        loadConfiguration(formType);
    }
    
    /**
     * Reload all form configurations
     */
    public void reloadAllConfigurations() {
        configCache.clear();
        loadFormConfigurations();
    }
}
