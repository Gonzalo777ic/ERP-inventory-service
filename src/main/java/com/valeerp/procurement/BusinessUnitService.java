package com.valeerp.procurement;

import com.valeerp.kernel.Actors;
import com.valeerp.kernel.DomainException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;

@Service
public class BusinessUnitService {

    private final BusinessUnitRepository repository;

    public BusinessUnitService(BusinessUnitRepository repository) {
        this.repository = repository;
    }

    @Transactional(readOnly = true)
    public List<BusinessUnit> list(Long legalEntityId) {
        if (legalEntityId == null) {
            throw new DomainException("La empresa es obligatoria");
        }
        return repository.findByLegalEntityIdOrderByNameAsc(legalEntityId);
    }

    @Transactional
    public BusinessUnit open(Long legalEntityId, String code, String name) {
        ensureCode(legalEntityId, code, null);
        return repository.save(BusinessUnit.open(legalEntityId, code, name));
    }

    @Transactional
    public BusinessUnit rename(Long id, String code, String name) {
        BusinessUnit unit = require(id);
        ensureCode(unit.getLegalEntityId(), code, id);
        unit.rename(code, name);
        return repository.save(unit);
    }

    @Transactional
    public void retire(Long id) {
        BusinessUnit unit = require(id);
        unit.retire(Actors.current(), Instant.now());
        repository.save(unit);
    }

    public BusinessUnit require(Long id) {
        if (id == null) {
            throw new DomainException("La unidad de negocio es obligatoria");
        }
        return repository.findById(id).orElseThrow(() -> new DomainException("Unidad de negocio no encontrada"));
    }

    private void ensureCode(Long legalEntityId, String code, Long currentId) {
        String normalized = code == null ? "" : code.trim();
        repository.findByLegalEntityIdAndCode(legalEntityId, normalized)
                .filter(found -> currentId == null || !currentId.equals(found.getId()))
                .ifPresent(found -> {
                    throw new DomainException("Ya existe una unidad de negocio con ese código");
                });
    }
}
