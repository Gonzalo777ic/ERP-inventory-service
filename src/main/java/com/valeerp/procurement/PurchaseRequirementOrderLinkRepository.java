package com.valeerp.procurement;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface PurchaseRequirementOrderLinkRepository extends JpaRepository<PurchaseRequirementOrderLink, Long> {

    List<PurchaseRequirementOrderLink> findByRequirementIdOrderByLinkedAtDesc(Long requirementId);

    List<PurchaseRequirementOrderLink> findByPurchaseOrderIdOrderByLinkedAtDesc(Long purchaseOrderId);

    Optional<PurchaseRequirementOrderLink> findByRequirementIdAndPurchaseOrderId(Long requirementId, Long purchaseOrderId);

    List<PurchaseRequirementOrderLink> findByRequirementIdAndStatus(Long requirementId, RequirementOrderLinkStatus status);

    List<PurchaseRequirementOrderLink> findByPurchaseOrderIdAndStatus(Long purchaseOrderId, RequirementOrderLinkStatus status);
}
