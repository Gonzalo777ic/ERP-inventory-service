package com.valeerp.procurement;

/**
 * Literales del fixture RFQ→OC→recepción. No viven en entidades.
 */
final class PurchaseFlowSeedData {

    static final String SUPPLIER_TAX_ID = "20999999001";
    static final String SUPPLIER_NAME = "Proveedor Fixture Compras SAC";
    static final String SUPPLIER_EMAIL = "compras-fixture@example.com";
    static final String SUPPLIER_PHONE = "999000111";
    static final String SUPPLIER_ADDRESS = "Av. Demo 100";
    static final String SUPPLIER_CONTACT = "Contacto Fixture";

    static final String FALLBACK_WAREHOUSE_CODE = "WH-MAIN";
    static final String FALLBACK_WAREHOUSE_NAME = "Almacén principal fixture";
    static final String FALLBACK_WAREHOUSE_ADDRESS = "Lima";

    static final String AGREEMENT_CODE = "FA-FIXTURE-001";
    static final String AGREEMENT_NOTES = "Acuerdo marco demo del flujo de compra";

    private PurchaseFlowSeedData() {
    }
}
