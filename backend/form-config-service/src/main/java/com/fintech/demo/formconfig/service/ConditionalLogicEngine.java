package com.fintech.demo.formconfig.service;

import com.fintech.demo.formconfig.model.ConditionalRule;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.List;
import java.util.Map;

@Service
@Slf4j
public class ConditionalLogicEngine {
    
    /**
     * Evaluate a conditional rule against form data
     */
    public boolean evaluateRule(ConditionalRule rule, Map<String, Object> formData) {
        String fieldKey = rule.getConditionField();
        Object fieldValue = formData.get(fieldKey);
        String expectedValue = rule.getConditionValue();
        
        log.debug("Evaluating rule: {} | Field: {} | Value: {} | Expected: {} | Operator: {}", 
                rule.getRuleName(), fieldKey, fieldValue, expectedValue, rule.getConditionOperator());
        
        switch (rule.getConditionOperator()) {
            case EQUALS:
                return equals(fieldValue, expectedValue);
                
            case NOT_EQUALS:
                return !equals(fieldValue, expectedValue);
                
            case GREATER_THAN:
                return greaterThan(fieldValue, expectedValue);
                
            case LESS_THAN:
                return lessThan(fieldValue, expectedValue);
                
            case GREATER_THAN_OR_EQUALS:
                return greaterThanOrEquals(fieldValue, expectedValue);
                
            case LESS_THAN_OR_EQUALS:
                return lessThanOrEquals(fieldValue, expectedValue);
                
            case CONTAINS:
                return contains(fieldValue, expectedValue);
                
            case NOT_CONTAINS:
                return !contains(fieldValue, expectedValue);
                
            case IN:
                return in(fieldValue, expectedValue);
                
            case NOT_IN:
                return !in(fieldValue, expectedValue);
                
            case IS_EMPTY:
                return isEmpty(fieldValue);
                
            case IS_NOT_EMPTY:
                return !isEmpty(fieldValue);
                
            default:
                log.warn("Unknown operator: {}", rule.getConditionOperator());
                return false;
        }
    }
    
    private boolean equals(Object value, String expected) {
        if (value == null && expected == null) return true;
        if (value == null || expected == null) return false;
        return value.toString().equalsIgnoreCase(expected);
    }
    
    private boolean greaterThan(Object value, String expected) {
        try {
            double val = Double.parseDouble(value.toString());
            double exp = Double.parseDouble(expected);
            return val > exp;
        } catch (Exception e) {
            log.warn("Cannot compare as numbers: {} > {}", value, expected);
            return false;
        }
    }
    
    private boolean lessThan(Object value, String expected) {
        try {
            double val = Double.parseDouble(value.toString());
            double exp = Double.parseDouble(expected);
            return val < exp;
        } catch (Exception e) {
            log.warn("Cannot compare as numbers: {} < {}", value, expected);
            return false;
        }
    }
    
    private boolean greaterThanOrEquals(Object value, String expected) {
        try {
            double val = Double.parseDouble(value.toString());
            double exp = Double.parseDouble(expected);
            return val >= exp;
        } catch (Exception e) {
            return false;
        }
    }
    
    private boolean lessThanOrEquals(Object value, String expected) {
        try {
            double val = Double.parseDouble(value.toString());
            double exp = Double.parseDouble(expected);
            return val <= exp;
        } catch (Exception e) {
            return false;
        }
    }
    
    private boolean contains(Object value, String expected) {
        if (value == null) return false;
        return value.toString().toLowerCase().contains(expected.toLowerCase());
    }
    
    private boolean in(Object value, String expected) {
        if (value == null) return false;
        // Expected format: "value1,value2,value3"
        List<String> expectedValues = Arrays.asList(expected.split(","));
        return expectedValues.stream()
                .anyMatch(exp -> exp.trim().equalsIgnoreCase(value.toString()));
    }
    
    private boolean isEmpty(Object value) {
        if (value == null) return true;
        if (value instanceof String) {
            return ((String) value).trim().isEmpty();
        }
        if (value instanceof List) {
            return ((List<?>) value).isEmpty();
        }
        return false;
    }
}
