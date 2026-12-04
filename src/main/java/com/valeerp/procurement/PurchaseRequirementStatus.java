package com.valeerp.procurement;

/** Estado del libro de requerimiento. Sin borrado físico. */
public enum PurchaseRequirementStatus {
    DRAFT("Borrador"),
    OPEN("Abierto"),
    CANCELLED("Anulado");

    private final String label;

    PurchaseRequirementStatus(String label) {
        this.label = label;
    }

    public String label() {
        return label;
    }
}
