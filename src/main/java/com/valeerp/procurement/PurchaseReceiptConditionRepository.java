package com.valeerp.procurement;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface PurchaseReceiptConditionRepository extends JpaRepository<PurchaseReceiptCondition, Long> {
    Optional<PurchaseReceiptCondition> findByCode(String code);
}
