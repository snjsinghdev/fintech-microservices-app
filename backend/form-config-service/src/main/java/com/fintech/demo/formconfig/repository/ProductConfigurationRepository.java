package com.fintech.demo.formconfig.repository;

import com.fintech.demo.formconfig.model.ProductConfiguration;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ProductConfigurationRepository extends JpaRepository<ProductConfiguration, Long> {
    
    Optional<ProductConfiguration> findByProductCode(String productCode);
    
    List<ProductConfiguration> findByProductCategory(String productCategory);
    
    List<ProductConfiguration> findByIsActiveTrue();
    
    List<ProductConfiguration> findByFormDefinitionId(Long formDefinitionId);
    
    boolean existsByProductCode(String productCode);
}
