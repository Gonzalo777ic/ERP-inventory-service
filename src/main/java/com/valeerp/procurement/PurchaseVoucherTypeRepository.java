package com.valeerp.procurement;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface PurchaseVoucherTypeRepository extends JpaRepository<PurchaseVoucherType, Long> {

    Optional<PurchaseVoucherType> findByCode(String code);
}
