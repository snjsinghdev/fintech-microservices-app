package com.fintech.demo.formconfig.repository;

import com.fintech.demo.formconfig.model.FormRoute;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface FormRouteRepository extends JpaRepository<FormRoute, Long> {
    
    List<FormRoute> findByFormDefinitionId(Long formDefinitionId);
    
    List<FormRoute> findByFromPageIdOrderByPriorityDesc(Long fromPageId);
    
    @Query("SELECT r FROM FormRoute r WHERE r.fromPage.id = :fromPageId AND r.isDefault = true")
    Optional<FormRoute> findDefaultRouteFromPage(Long fromPageId);
    
    List<FormRoute> findByRouteType(FormRoute.RouteType routeType);
    
    @Query("SELECT r FROM FormRoute r WHERE r.formDefinition.id = :formDefId AND r.routeType = 'CONDITIONAL' ORDER BY r.priority DESC")
    List<FormRoute> findConditionalRoutesByFormDefinition(Long formDefId);
}
