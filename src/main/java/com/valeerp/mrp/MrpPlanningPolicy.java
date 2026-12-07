package com.valeerp.mrp;

/**
 * Política de planificación MRP. Alineada con la ventana de ventas del comercial.
 */
public final class MrpPlanningPolicy {

    /** Meses históricos de venta usados para proyectar el próximo periodo. */
    public static final int SALES_LOOKBACK_MONTHS = 3;

    private MrpPlanningPolicy() {
    }
}
