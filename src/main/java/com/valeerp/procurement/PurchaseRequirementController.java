package com.valeerp.procurement;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/purchasing/requirements")
public class PurchaseRequirementController {

    private final PurchaseRequirementService service;

    public PurchaseRequirementController(PurchaseRequirementService service) {
        this.service = service;
    }

    @GetMapping
    public List<PurchaseRequirementViews.Summary> list(@RequestParam Long legalEntityId) {
        return service.list(legalEntityId);
    }

    @GetMapping("/{id}")
    public PurchaseRequirementViews.Detail detail(@PathVariable Long id) {
        return service.detail(id);
    }

    @PostMapping
    public ResponseEntity<PurchaseRequirementViews.Summary> draft(@Valid @RequestBody PurchaseRequirementCommands.Create request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.draft(request));
    }

    @PutMapping("/{id}/description")
    public PurchaseRequirementViews.Summary rewrite(
            @PathVariable Long id,
            @Valid @RequestBody PurchaseRequirementCommands.Rewrite request
    ) {
        return service.rewrite(id, request);
    }

    @PostMapping("/{id}/open")
    public PurchaseRequirementViews.Summary open(@PathVariable Long id) {
        return service.open(id);
    }

    @PostMapping("/{id}/cancel")
    public PurchaseRequirementViews.Summary cancel(
            @PathVariable Long id,
            @RequestBody(required = false) PurchaseRequirementCommands.Cancel request
    ) {
        return service.cancel(id, request);
    }

    @PostMapping("/{id}/orders")
    public ResponseEntity<PurchaseRequirementViews.OrderLink> linkOrder(
            @PathVariable Long id,
            @Valid @RequestBody PurchaseRequirementCommands.LinkOrder request
    ) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.linkOrder(id, request.purchaseOrderId()));
    }

    @PostMapping("/{id}/orders/{purchaseOrderId}/detach")
    public PurchaseRequirementViews.OrderLink detachOrder(@PathVariable Long id, @PathVariable Long purchaseOrderId) {
        return service.detachOrder(id, purchaseOrderId);
    }

    @GetMapping("/by-order/{purchaseOrderId}")
    public List<PurchaseRequirementViews.RequirementLink> byOrder(@PathVariable Long purchaseOrderId) {
        return service.requirementsOfOrder(purchaseOrderId);
    }

    @PostMapping("/by-order/{purchaseOrderId}")
    public ResponseEntity<PurchaseRequirementViews.OrderLink> linkFromOrder(
            @PathVariable Long purchaseOrderId,
            @Valid @RequestBody PurchaseRequirementCommands.LinkRequirement request
    ) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(service.linkRequirementFromOrder(purchaseOrderId, request.requirementId()));
    }
}
