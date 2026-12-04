package com.valeerp.procurement;

import com.valeerp.kernel.DomainException;

/** Documento con el que se identifica al proveedor. */
public enum SupplierDocumentKind {
    RUC_20("RUC 20"),
    RUC_10("RUC 10"),
    DNI("DNI"),
    PASSPORT("Pasaporte"),
    CPTP("CPTP"),
    FOREIGN_TAX_ID("Doc. trib. no domiciliado"),
    NO_RUC("Sin RUC");

    private final String label;

    SupplierDocumentKind(String label) {
        this.label = label;
    }

    public String label() {
        return label;
    }

    public boolean lookupsRuc() {
        return this == RUC_20 || this == RUC_10;
    }

    public boolean lookupsDni() {
        return this == DNI;
    }

    public static SupplierDocumentKind require(String raw) {
        if (raw == null || raw.isBlank()) {
            throw new DomainException("El tipo de documento es obligatorio");
        }
        try {
            return SupplierDocumentKind.valueOf(raw.trim());
        } catch (IllegalArgumentException ex) {
            throw new DomainException("Tipo de documento no soportado");
        }
    }
}
