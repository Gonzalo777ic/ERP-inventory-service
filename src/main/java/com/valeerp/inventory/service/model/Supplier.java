package com.valeerp.inventory.service.model;

import com.valeerp.kernel.SoftDeletable;
import com.valeerp.procurement.StreetType;
import com.valeerp.procurement.SupplierDocumentKind;
import com.valeerp.procurement.SupplierStanding;
import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import lombok.NoArgsConstructor;


@Entity
@Table(name = "suppliers")
@Data
@NoArgsConstructor
public class Supplier extends SoftDeletable {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "El nombre del proveedor es obligatorio")
    @Column(nullable = false)
    private String name;

    @Column(unique = true, nullable = false)
    @NotBlank(message = "La identificación fiscal (taxId) es obligatoria")
    private String taxId;

    @Email(message = "El formato del email no es válido")
    private String email;

    private String phone;

    private String address;

    @Column(length = 100)
    private String contactName;

    @Column(name = "country_code", length = 2)
    private String countryCode;

    @Enumerated(EnumType.STRING)
    @Column(name = "document_kind", length = 32)
    private SupplierDocumentKind documentKind;

    @Enumerated(EnumType.STRING)
    @Column(length = 16)
    private SupplierStanding standing;

    @Column(name = "special_code", length = 30)
    private String specialCode;

    @Column(name = "mtc_authorization", length = 40)
    private String mtcAuthorization;

    @Column(name = "voucher_type_id")
    private Long voucherTypeId;

    @Column(name = "currency_code", length = 3)
    private String currencyCode;

    @Column(name = "payment_term_id")
    private Long paymentTermId;

    @Column(name = "tax_rate_id")
    private Long taxRateId;

    @Enumerated(EnumType.STRING)
    @Column(name = "street_type", length = 16)
    private StreetType streetType;

    @Column(name = "street_name", length = 150)
    private String streetName;

    @Column(name = "street_number", length = 20)
    private String streetNumber;

    @Column(length = 20)
    private String apartment;

    @Column(length = 80)
    private String district;

    public static Supplier registered(String name, String taxId, String email, String phone, String address, String contactName) {
        Supplier supplier = new Supplier();
        supplier.name = name;
        supplier.taxId = taxId;
        supplier.email = email;
        supplier.phone = phone;
        supplier.address = address;
        supplier.contactName = contactName;
        supplier.standing = SupplierStanding.APPROVED;
        return supplier;
    }

    public void applyFrom(Supplier incoming) {
        this.name = incoming.name;
        this.taxId = incoming.taxId;
        this.email = blank(incoming.email);
        this.phone = blank(incoming.phone);
        this.address = blank(incoming.address);
        this.contactName = blank(incoming.contactName);
        this.countryCode = blank(incoming.countryCode);
        this.documentKind = incoming.documentKind;
        this.standing = incoming.standing == null ? SupplierStanding.APPROVED : incoming.standing;
        this.specialCode = blank(incoming.specialCode);
        this.mtcAuthorization = blank(incoming.mtcAuthorization);
        this.voucherTypeId = incoming.voucherTypeId;
        this.currencyCode = blank(incoming.currencyCode);
        this.paymentTermId = incoming.paymentTermId;
        this.taxRateId = incoming.taxRateId;
        this.streetType = incoming.streetType;
        this.streetName = blank(incoming.streetName);
        this.streetNumber = blank(incoming.streetNumber);
        this.apartment = blank(incoming.apartment);
        this.district = blank(incoming.district);
    }

    public void normalize() {
        this.email = blank(email);
        this.phone = blank(phone);
        this.address = blank(address);
        this.contactName = blank(contactName);
        this.countryCode = blank(countryCode);
        this.specialCode = blank(specialCode);
        this.mtcAuthorization = blank(mtcAuthorization);
        this.currencyCode = blank(currencyCode);
        this.streetName = blank(streetName);
        this.streetNumber = blank(streetNumber);
        this.apartment = blank(apartment);
        this.district = blank(district);
        if (standing == null) {
            standing = SupplierStanding.APPROVED;
        }
    }

    private static String blank(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }
}
