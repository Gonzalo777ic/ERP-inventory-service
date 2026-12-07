package com.valeerp.procurement;

import com.valeerp.procurement.PurchaseCatalogSeedData.NamedCode;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/**
 * Catálogo inicial de comprobantes, formas de pago y condiciones de recepción.
 * Datos en {@link PurchaseCatalogSeedData}.
 */
@Component
@Order(50)
public class PurchaseCatalogSeeder implements ApplicationRunner {

    private final PurchaseVoucherTypeRepository voucherTypes;
    private final PurchasePaymentTermRepository paymentTerms;
    private final PurchaseReceiptConditionRepository receiptConditions;

    public PurchaseCatalogSeeder(
            PurchaseVoucherTypeRepository voucherTypes,
            PurchasePaymentTermRepository paymentTerms,
            PurchaseReceiptConditionRepository receiptConditions
    ) {
        this.voucherTypes = voucherTypes;
        this.paymentTerms = paymentTerms;
        this.receiptConditions = receiptConditions;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        if (voucherTypes.count() == 0) {
            for (NamedCode row : PurchaseCatalogSeedData.vouchers()) {
                voucherTypes.save(PurchaseVoucherType.open(row.code(), row.name()));
            }
        }
        if (paymentTerms.count() == 0) {
            for (NamedCode row : PurchaseCatalogSeedData.paymentTerms()) {
                paymentTerms.save(PurchasePaymentTerm.open(row.code(), row.name()));
            }
        }
        if (receiptConditions.count() == 0) {
            for (NamedCode row : PurchaseCatalogSeedData.receiptConditions()) {
                receiptConditions.save(PurchaseReceiptCondition.open(row.code(), row.name()));
            }
        }
    }
}
