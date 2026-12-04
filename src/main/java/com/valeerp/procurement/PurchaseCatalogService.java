package com.valeerp.procurement;

import com.valeerp.kernel.Actors;
import com.valeerp.kernel.DomainException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;

@Service
public class PurchaseCatalogService {

    private final PurchaseVoucherTypeRepository voucherTypes;
    private final PurchasePaymentTermRepository paymentTerms;
    private final PurchaseReceiptConditionRepository receiptConditions;

    public PurchaseCatalogService(
            PurchaseVoucherTypeRepository voucherTypes,
            PurchasePaymentTermRepository paymentTerms,
            PurchaseReceiptConditionRepository receiptConditions
    ) {
        this.voucherTypes = voucherTypes;
        this.paymentTerms = paymentTerms;
        this.receiptConditions = receiptConditions;
    }

    @Transactional(readOnly = true)
    public List<PurchaseVoucherType> voucherTypes() {
        return voucherTypes.findAll();
    }

    @Transactional
    public PurchaseVoucherType openVoucher(String code, String name) {
        ensureVoucherCode(code, null);
        return voucherTypes.save(PurchaseVoucherType.open(code, name));
    }

    @Transactional
    public PurchaseVoucherType renameVoucher(Long id, String code, String name) {
        PurchaseVoucherType type = voucherTypes.findById(id)
                .orElseThrow(() -> new DomainException("Tipo de comprobante no encontrado"));
        ensureVoucherCode(code, id);
        type.rename(code, name);
        return voucherTypes.save(type);
    }

    @Transactional
    public void retireVoucher(Long id) {
        PurchaseVoucherType type = voucherTypes.findById(id)
                .orElseThrow(() -> new DomainException("Tipo de comprobante no encontrado"));
        type.retire(Actors.current(), Instant.now());
        voucherTypes.save(type);
    }

    @Transactional(readOnly = true)
    public List<PurchasePaymentTerm> paymentTerms() {
        return paymentTerms.findAll();
    }

    @Transactional
    public PurchasePaymentTerm openTerm(String code, String name) {
        ensureTermCode(code, null);
        return paymentTerms.save(PurchasePaymentTerm.open(code, name));
    }

    @Transactional
    public PurchasePaymentTerm renameTerm(Long id, String code, String name) {
        PurchasePaymentTerm term = paymentTerms.findById(id)
                .orElseThrow(() -> new DomainException("Forma de pago no encontrada"));
        ensureTermCode(code, id);
        term.rename(code, name);
        return paymentTerms.save(term);
    }

    @Transactional
    public void retireTerm(Long id) {
        PurchasePaymentTerm term = paymentTerms.findById(id)
                .orElseThrow(() -> new DomainException("Forma de pago no encontrada"));
        term.retire(Actors.current(), Instant.now());
        paymentTerms.save(term);
    }

    @Transactional(readOnly = true)
    public List<PurchaseReceiptCondition> receiptConditions() {
        return receiptConditions.findAll();
    }

    @Transactional
    public PurchaseReceiptCondition openReceiptCondition(String code, String name) {
        ensureReceiptConditionCode(code, null);
        return receiptConditions.save(PurchaseReceiptCondition.open(code, name));
    }

    @Transactional
    public PurchaseReceiptCondition renameReceiptCondition(Long id, String code, String name) {
        PurchaseReceiptCondition condition = receiptConditions.findById(id)
                .orElseThrow(() -> new DomainException("Condición de recepción no encontrada"));
        ensureReceiptConditionCode(code, id);
        condition.rename(code, name);
        return receiptConditions.save(condition);
    }

    @Transactional
    public void retireReceiptCondition(Long id) {
        PurchaseReceiptCondition condition = receiptConditions.findById(id)
                .orElseThrow(() -> new DomainException("Condición de recepción no encontrada"));
        condition.retire(Actors.current(), Instant.now());
        receiptConditions.save(condition);
    }

    public PurchaseVoucherType requireVoucher(Long id) {
        return voucherTypes.findById(id).orElseThrow(() -> new DomainException("Tipo de comprobante no encontrado"));
    }

    public PurchasePaymentTerm requirePaymentTerm(Long id) {
        return paymentTerms.findById(id).orElseThrow(() -> new DomainException("Forma de pago no encontrada"));
    }

    public PurchaseReceiptCondition requireReceiptCondition(Long id) {
        return receiptConditions.findById(id).orElseThrow(() -> new DomainException("Condición de recepción no encontrada"));
    }

    private void ensureVoucherCode(String code, Long currentId) {
        voucherTypes.findByCode(code == null ? "" : code.trim())
                .filter(found -> currentId == null || !currentId.equals(found.getId()))
                .ifPresent(found -> { throw new DomainException("Ya existe un comprobante con ese código"); });
    }

    private void ensureTermCode(String code, Long currentId) {
        paymentTerms.findByCode(code == null ? "" : code.trim())
                .filter(found -> currentId == null || !currentId.equals(found.getId()))
                .ifPresent(found -> { throw new DomainException("Ya existe una forma de pago con ese código"); });
    }

    private void ensureReceiptConditionCode(String code, Long currentId) {
        receiptConditions.findByCode(code == null ? "" : code.trim())
                .filter(found -> currentId == null || !currentId.equals(found.getId()))
                .ifPresent(found -> { throw new DomainException("Ya existe una condición con ese código"); });
    }
}
