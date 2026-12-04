package com.valeerp.procurement;

import com.valeerp.kernel.DomainException;

public enum PurchaseReceptionMethod {
    RECEIPT_TO_INVOICE("Recepción a factura"),
    INVOICE_TO_RECEIPT("Factura a recepción");

    private final String label;

    PurchaseReceptionMethod(String label) {
        this.label = label;
    }

    public String label() { return label; }

    public static PurchaseReceptionMethod require(String raw) {
        if (raw == null || raw.isBlank()) throw new DomainException("El método es obligatorio");
        try { return valueOf(raw.trim()); } catch (IllegalArgumentException ex) { throw new DomainException("Método no soportado"); }
    }
}
