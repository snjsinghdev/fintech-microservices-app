package com.fintech.demo.formconfig;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

@SpringBootApplication
@EnableJpaAuditing
public class FormConfigServiceApplication {
    
    public static void main(String[] args) {
        SpringApplication.run(FormConfigServiceApplication.class, args);
    }
}
