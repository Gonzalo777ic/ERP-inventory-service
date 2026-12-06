package com.valeerp.production;

import com.valeerp.kernel.DomainException;

/**
 * Ciclo de costeo / producción. Política del contexto: 1 a 4.
 */
public enum ProductionCycle {
    CYCLE_1(1, "Ciclo 1"),
    CYCLE_2(2, "Ciclo 2"),
    CYCLE_3(3, "Ciclo 3"),
    CYCLE_4(4, "Ciclo 4");

    private final int number;
    private final String label;

    ProductionCycle(int number, String label) {
        this.number = number;
        this.label = label;
    }

    public int number() {
        return number;
    }

    public String label() {
        return label;
    }

    public static ProductionCycle require(Integer number) {
        if (number == null) {
            throw new DomainException("El ciclo de producción es obligatorio");
        }
        for (ProductionCycle cycle : values()) {
            if (cycle.number == number) {
                return cycle;
            }
        }
        throw new DomainException("El ciclo de producción debe ser 1, 2, 3 o 4");
    }
}
