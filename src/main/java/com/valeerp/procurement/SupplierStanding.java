package com.valeerp.procurement;

import com.valeerp.kernel.DomainException;

/** Situación comercial del proveedor. */
public enum SupplierStanding {
    APPROVED("Aprobado"),
    BLOCKED("Bloqueado"),
    SSCO("Proveedor SSCO");

    private final String label;

    SupplierStanding(String label) {
        this.label = label;
    }

    public String label() {
        return label;
    }

    public static SupplierStanding require(String raw) {
        if (raw == null || raw.isBlank()) {
            throw new DomainException("El estado del proveedor es obligatorio");
        }
        try {
            return SupplierStanding.valueOf(raw.trim());
        } catch (IllegalArgumentException ex) {
            throw new DomainException("Estado de proveedor no soportado");
        }
    }
}
