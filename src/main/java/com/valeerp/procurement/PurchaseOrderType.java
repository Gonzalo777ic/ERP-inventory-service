package com.valeerp.procurement;

import com.valeerp.kernel.DomainException;

public enum PurchaseOrderType {
    LOCAL("Local"),
    IMPORT("Importación");

    private final String label;

    PurchaseOrderType(String label) {
        this.label = label;
    }

    public String label() {
        return label;
    }

    public static PurchaseOrderType require(String raw) {
        if (raw == null || raw.isBlank()) throw new DomainException("El tipo de OC es obligatorio");
        try { return valueOf(raw.trim()); } catch (IllegalArgumentException ex) { throw new DomainException("Tipo de OC no soportado"); }
    }
}
