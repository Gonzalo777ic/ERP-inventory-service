package com.valeerp.production;

import com.valeerp.production.ProductionOrderDtos.LineQuantityRequest;
import com.valeerp.production.ProductionOrderDtos.LineWriteRequest;
import com.valeerp.production.ProductionOrderDtos.Response;
import com.valeerp.production.ProductionOrderDtos.WriteRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/production/orders")
public class ProductionOrderController {

    private static final String STAFF = "hasAnyAuthority('ROLE_ADMIN', 'ROLE_VENDOR', 'ROLE_INVENTORY_MANAGER')";
    private static final String READ = "hasAnyAuthority('ROLE_ADMIN', 'ROLE_VENDOR', 'ROLE_INVENTORY_MANAGER', 'ROLE_AUDITOR')";

    private final ProductionOrderService productionOrderService;

    public ProductionOrderController(ProductionOrderService productionOrderService) {
        this.productionOrderService = productionOrderService;
    }

    @GetMapping
    @PreAuthorize(READ)
    public List<Response> list(@RequestParam(required = false) Long legalEntityId) {
        return productionOrderService.list(legalEntityId);
    }

    @GetMapping("/{id}")
    @PreAuthorize(READ)
    public Response get(@PathVariable Long id) {
        return productionOrderService.get(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize(STAFF)
    public Response create(@Valid @RequestBody WriteRequest request) {
        return productionOrderService.create(request);
    }

    @PutMapping("/{id}")
    @PreAuthorize(STAFF)
    public Response update(@PathVariable Long id, @Valid @RequestBody WriteRequest request) {
        return productionOrderService.update(id, request);
    }

    @PostMapping("/{id}/lines")
    @PreAuthorize(STAFF)
    public Response addLine(@PathVariable Long id, @Valid @RequestBody LineWriteRequest request) {
        return productionOrderService.addLine(id, request);
    }

    @PutMapping("/{id}/lines/{lineId}")
    @PreAuthorize(STAFF)
    public Response rewriteLine(
            @PathVariable Long id,
            @PathVariable Long lineId,
            @Valid @RequestBody LineQuantityRequest request
    ) {
        return productionOrderService.rewriteLineQuantity(id, lineId, request);
    }

    @PostMapping("/{id}/lines/{lineId}/remove")
    @PreAuthorize(STAFF)
    public Response removeLine(@PathVariable Long id, @PathVariable Long lineId) {
        return productionOrderService.removeLine(id, lineId);
    }

    @PostMapping("/{id}/open")
    @PreAuthorize(STAFF)
    public Response open(@PathVariable Long id) {
        return productionOrderService.open(id);
    }

    @PostMapping("/{id}/finalize")
    @PreAuthorize(STAFF)
    public Response finalizeOrder(@PathVariable Long id) {
        return productionOrderService.finalize(id);
    }

    @PostMapping("/{id}/cancel")
    @PreAuthorize(STAFF)
    public Response cancel(@PathVariable Long id) {
        return productionOrderService.cancel(id);
    }
}
