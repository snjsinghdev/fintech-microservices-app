package com.fintech.demo.formconfig.repository;

import com.fintech.demo.formconfig.model.ConditionalRule;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ConditionalRuleRepository extends JpaRepository<ConditionalRule, Long> {
    
    List<ConditionalRule> findByFormDefinitionId(Long formDefinitionId);
    
    List<ConditionalRule> findByTargetTypeAndTargetId(ConditionalRule.TargetType targetType, Long targetId);
    
    List<ConditionalRule> findByRuleType(ConditionalRule.RuleType ruleType);
    
    @Query("SELECT r FROM ConditionalRule r WHERE r.formDefinition.id = :formDefId AND r.isActive = true")
    List<ConditionalRule> findActiveRulesByFormDefinition(Long formDefId);
    
    @Query("SELECT r FROM ConditionalRule r WHERE r.conditionField = :fieldKey AND r.isActive = true")
    List<ConditionalRule> findRulesByConditionField(String fieldKey);
}
