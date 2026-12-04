package com.valeerp.procurement;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface BusinessUnitRepository extends JpaRepository<BusinessUnit, Long> {

    List<BusinessUnit> findByLegalEntityIdOrderByNameAsc(Long legalEntityId);

    Optional<BusinessUnit> findByLegalEntityIdAndCode(Long legalEntityId, String code);
}
