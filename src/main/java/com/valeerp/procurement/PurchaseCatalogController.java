package com.valeerp.procurement;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * Catálogos de compras: países, monedas, comprobantes, formas de pago y condiciones.
 */
@RestController
@RequestMapping("/api/v1/purchasing")
public class PurchaseCatalogController {

    private final PurchaseCatalogService catalog;

    public PurchaseCatalogController(PurchaseCatalogService catalog) {
        this.catalog = catalog;
    }

    @GetMapping("/catalog")
    public ReferenceCatalog reference() {
        return new ReferenceCatalog(
                WorldCatalog.documentKinds().toList(),
                WorldCatalog.standings().toList(),
                WorldCatalog.streetTypes().toList(),
                WorldCatalog.countries().toList(),
                WorldCatalog.currencies().toList(),
                WorldCatalog.purchaseOrderTypes().toList(),
                WorldCatalog.purchaseOrderSubtypes().toList(),
                WorldCatalog.receptionMethods().toList()
        );
    }

    @GetMapping("/voucher-types")
    public List<NamedOption> voucherTypes() { return catalog.voucherTypes().stream().map(NamedOption::from).toList(); }

    @PostMapping("/voucher-types")
    public ResponseEntity<NamedOption> openVoucher(@RequestBody CodeName request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(NamedOption.from(catalog.openVoucher(request.code(), request.name())));
    }

    @PutMapping("/voucher-types/{id}")
    public NamedOption renameVoucher(@PathVariable Long id, @RequestBody CodeName request) {
        return NamedOption.from(catalog.renameVoucher(id, request.code(), request.name()));
    }

    @PostMapping("/voucher-types/{id}/retire")
    public ResponseEntity<Void> retireVoucher(@PathVariable Long id) { catalog.retireVoucher(id); return ResponseEntity.noContent().build(); }

    @GetMapping("/payment-terms")
    public List<NamedOption> paymentTerms() { return catalog.paymentTerms().stream().map(NamedOption::from).toList(); }

    @PostMapping("/payment-terms")
    public ResponseEntity<NamedOption> openTerm(@RequestBody CodeName request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(NamedOption.from(catalog.openTerm(request.code(), request.name())));
    }

    @PutMapping("/payment-terms/{id}")
    public NamedOption renameTerm(@PathVariable Long id, @RequestBody CodeName request) {
        return NamedOption.from(catalog.renameTerm(id, request.code(), request.name()));
    }

    @PostMapping("/payment-terms/{id}/retire")
    public ResponseEntity<Void> retireTerm(@PathVariable Long id) { catalog.retireTerm(id); return ResponseEntity.noContent().build(); }

    @GetMapping("/receipt-conditions")
    public List<NamedOption> receiptConditions() { return catalog.receiptConditions().stream().map(NamedOption::from).toList(); }

    @PostMapping("/receipt-conditions")
    public ResponseEntity<NamedOption> openReceiptCondition(@RequestBody CodeName request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(NamedOption.from(catalog.openReceiptCondition(request.code(), request.name())));
    }

    @PutMapping("/receipt-conditions/{id}")
    public NamedOption renameReceiptCondition(@PathVariable Long id, @RequestBody CodeName request) {
        return NamedOption.from(catalog.renameReceiptCondition(id, request.code(), request.name()));
    }

    @PostMapping("/receipt-conditions/{id}/retire")
    public ResponseEntity<Void> retireReceiptCondition(@PathVariable Long id) { catalog.retireReceiptCondition(id); return ResponseEntity.noContent().build(); }

    public record CodeName(String code, String name) {}

    public record NamedOption(Long id, String code, String name) {
        static NamedOption from(PurchaseVoucherType type) { return new NamedOption(type.getId(), type.getCode(), type.getName()); }
        static NamedOption from(PurchasePaymentTerm term) { return new NamedOption(term.getId(), term.getCode(), term.getName()); }
        static NamedOption from(PurchaseReceiptCondition condition) { return new NamedOption(condition.getId(), condition.getCode(), condition.getName()); }
    }

    public record ReferenceCatalog(
            List<WorldCatalog.Option> documentKinds,
            List<WorldCatalog.Option> standings,
            List<WorldCatalog.Option> streetTypes,
            List<WorldCatalog.Option> countries,
            List<WorldCatalog.Option> currencies,
            List<WorldCatalog.Option> orderTypes,
            List<WorldCatalog.Option> orderSubtypes,
            List<WorldCatalog.Option> receptionMethods
    ) {}
}
