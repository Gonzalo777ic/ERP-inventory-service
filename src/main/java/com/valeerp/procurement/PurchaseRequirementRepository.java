package com.valeerp.procurement;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PurchaseRequirementRepository extends JpaRepository<PurchaseRequirement, Long> {

    List<PurchaseRequirement> findByLegalEntityIdOrderByRequestedAtDesc(Long legalEntityId);
}
