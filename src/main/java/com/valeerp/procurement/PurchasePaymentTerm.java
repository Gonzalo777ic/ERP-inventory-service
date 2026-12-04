package com.valeerp.procurement;

import com.valeerp.kernel.DomainException;
import com.valeerp.kernel.SoftDeletable;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/** Forma de pago de compra. El negocio la cambia sin redeploy. */
@Entity
@Table(name = "purchase_payment_terms")
public class PurchasePaymentTerm extends SoftDeletable {

    public static final int CODE_MAX = 16;
    public static final int NAME_MAX = 80;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = CODE_MAX)
    private String code;

    @Column(nullable = false, length = NAME_MAX)
    private String name;

    protected PurchasePaymentTerm() {
    }

    public static PurchasePaymentTerm open(String code, String name) {
        PurchasePaymentTerm term = new PurchasePaymentTerm();
        term.rename(code, name);
        return term;
    }

    public void rename(String code, String name) {
        if (code == null || code.isBlank() || code.trim().length() > CODE_MAX) {
            throw new DomainException("El código de la forma de pago es obligatorio");
        }
        if (name == null || name.isBlank() || name.trim().length() > NAME_MAX) {
            throw new DomainException("El nombre de la forma de pago es obligatorio");
        }
        this.code = code.trim();
        this.name = name.trim();
    }

    public Long getId() {
        return id;
    }

    public String getCode() {
        return code;
    }

    public String getName() {
        return name;
    }
}
