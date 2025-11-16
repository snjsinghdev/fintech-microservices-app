package com.fintech.demo.application.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Formly form configuration model
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FormConfiguration {
    private String formType;
    private String version;
    private Object fields; // JSON array of Formly field configurations
    private Object model; // Default model values
    private Object options; // Form options
}
