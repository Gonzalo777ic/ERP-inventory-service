package com.valeerp.procurement;

import com.valeerp.kernel.DomainException;
import com.valeerp.kernel.SoftDeletable;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/** Tipo de comprobante de compra. El negocio lo cambia sin redeploy. */
@Entity
@Table(name = "purchase_voucher_types")
public class PurchaseVoucherType extends SoftDeletable {

    public static final int CODE_MAX = 16;
    public static final int NAME_MAX = 120;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = CODE_MAX)
    private String code;

    @Column(nullable = false, length = NAME_MAX)
    private String name;

    protected PurchaseVoucherType() {
    }

    public static PurchaseVoucherType open(String code, String name) {
        PurchaseVoucherType type = new PurchaseVoucherType();
        type.rename(code, name);
        return type;
    }

    public void rename(String code, String name) {
        this.code = required(code, CODE_MAX, "El código del comprobante es obligatorio");
        this.name = required(name, NAME_MAX, "El nombre del comprobante es obligatorio");
    }

    private static String required(String raw, int max, String message) {
        if (raw == null || raw.isBlank() || raw.trim().length() > max) {
            throw new DomainException(message);
        }
        return raw.trim();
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
