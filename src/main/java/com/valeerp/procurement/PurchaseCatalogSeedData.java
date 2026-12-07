package com.valeerp.procurement;

import java.util.List;

/**
 * Catálogo inicial de compras (fixtures). No vive en entidades ni controladores.
 */
final class PurchaseCatalogSeedData {

    private PurchaseCatalogSeedData() {
    }

    record NamedCode(String code, String name) {
    }

    static List<NamedCode> vouchers() {
        return List.of(
                new NamedCode("01", "Factura Electrónica"),
                new NamedCode("01-IE", "Factura Inafecta Electrónica SIN IGV"),
                new NamedCode("01-IM", "Factura Inafecta manual SIN IGV"),
                new NamedCode("FM", "Factura Manual"),
                new NamedCode("TF-IGV", "Ticket Factura con IGV"),
                new NamedCode("TF-SIGV", "Ticket factura sin IGV"),
                new NamedCode("91", "Comprobante no Domiciliado")
        );
    }

    static List<NamedCode> paymentTerms() {
        return List.of(
                new NamedCode("CONTADO", "Contado"),
                new NamedCode("CREDITO", "A crédito")
        );
    }

    static List<NamedCode> receiptConditions() {
        return List.of(
                new NamedCode("PARCIAL", "Recepción parcial permitida"),
                new NamedCode("TOTAL", "Recepción total requerida")
        );
    }
}
