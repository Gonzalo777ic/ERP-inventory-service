package com.valeerp.procurement;

import com.valeerp.kernel.DomainException;
import com.valeerp.kernel.SoftDeletable;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/**
 * Unidad de negocio de una empresa (entidad legal). Maestro: baja lógica.
 */
@Entity
@Table(name = "business_units")
public class BusinessUnit extends SoftDeletable {

    public static final int CODE_MAX = 32;
    public static final int NAME_MAX = 120;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "legal_entity_id", nullable = false)
    private Long legalEntityId;

    @Column(nullable = false, length = CODE_MAX)
    private String code;

    @Column(nullable = false, length = NAME_MAX)
    private String name;

    protected BusinessUnit() {
    }

    public static BusinessUnit open(Long legalEntityId, String code, String name) {
        if (legalEntityId == null) {
            throw new DomainException("La empresa es obligatoria");
        }
        BusinessUnit unit = new BusinessUnit();
        unit.legalEntityId = legalEntityId;
        unit.rename(code, name);
        return unit;
    }

    public void rename(String code, String name) {
        if (code == null || code.isBlank() || code.trim().length() > CODE_MAX) {
            throw new DomainException("El código de la unidad de negocio es obligatorio");
        }
        if (name == null || name.isBlank() || name.trim().length() > NAME_MAX) {
            throw new DomainException("El nombre de la unidad de negocio es obligatorio");
        }
        this.code = code.trim();
        this.name = name.trim();
    }

    public Long getId() {
        return id;
    }

    public Long getLegalEntityId() {
        return legalEntityId;
    }

    public String getCode() {
        return code;
    }

    public String getName() {
        return name;
    }
}
