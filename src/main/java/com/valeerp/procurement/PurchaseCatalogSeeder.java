package com.valeerp.procurement;

import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/**
 * Catálogo inicial de comprobantes y formas de pago. Después se edita en configuración de compras.
 */
@Component
@Order(50)
public class PurchaseCatalogSeeder implements ApplicationRunner {

    private static final String[][] VOUCHERS = {
            {"01", "Factura Electrónica"},
            {"01-IE", "Factura Inafecta Electrónica SIN IGV"},
            {"01-IM", "Factura Inafecta manual SIN IGV"},
            {"FM", "Factura Manual"},
            {"TF-IGV", "Ticket Factura con IGV"},
            {"TF-SIGV", "Ticket factura sin IGV"},
            {"91", "Comprobante no Domiciliado"}
    };

    private static final String[][] TERMS = {
            {"CONTADO", "Contado"},
            {"CREDITO", "A crédito"}
    };

    private final PurchaseVoucherTypeRepository voucherTypes;
    private final PurchasePaymentTermRepository paymentTerms;

    public PurchaseCatalogSeeder(PurchaseVoucherTypeRepository voucherTypes, PurchasePaymentTermRepository paymentTerms) {
        this.voucherTypes = voucherTypes;
        this.paymentTerms = paymentTerms;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        if (voucherTypes.count() == 0) {
            for (String[] row : VOUCHERS) {
                voucherTypes.save(PurchaseVoucherType.open(row[0], row[1]));
            }
        }
        if (paymentTerms.count() == 0) {
            for (String[] row : TERMS) {
                paymentTerms.save(PurchasePaymentTerm.open(row[0], row[1]));
            }
        }
    }
}
