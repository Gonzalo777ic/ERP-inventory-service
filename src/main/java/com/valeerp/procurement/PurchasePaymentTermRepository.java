package com.valeerp.procurement;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface PurchasePaymentTermRepository extends JpaRepository<PurchasePaymentTerm, Long> {

    Optional<PurchasePaymentTerm> findByCode(String code);
}
