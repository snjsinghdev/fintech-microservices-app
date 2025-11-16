package com.fintech.demo.formconfig.repository;

import com.fintech.demo.formconfig.model.FormAdminRole;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface FormAdminRoleRepository extends JpaRepository<FormAdminRole, Long> {
    
    Optional<FormAdminRole> findByUsername(String username);
    
    List<FormAdminRole> findByRole(FormAdminRole.AdminRole role);
    
    List<FormAdminRole> findByIsActiveTrue();
    
    boolean existsByUsername(String username);
}
