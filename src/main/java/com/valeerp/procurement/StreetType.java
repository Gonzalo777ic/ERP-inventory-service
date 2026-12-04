package com.valeerp.procurement;

/** Tipo de vía del domicilio fiscal. */
public enum StreetType {
    JR("Jr."),
    AV("Av."),
    CAL("Cal."),
    MZ("Mz."),
    PROLONG("Prolon."),
    PSJE("Psje.");

    private final String label;

    StreetType(String label) {
        this.label = label;
    }

    public String label() {
        return label;
    }
}
