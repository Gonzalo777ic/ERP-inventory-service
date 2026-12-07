package com.valeerp.mrp;

import com.valeerp.mrp.MrpFinishedProductDtos.FinishedProductListResponse;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/mrp/finished-products")
public class MrpFinishedProductController {

    private final MrpFinishedProductService finishedProductService;

    public MrpFinishedProductController(MrpFinishedProductService finishedProductService) {
        this.finishedProductService = finishedProductService;
    }

    @GetMapping
    @PreAuthorize("hasAnyAuthority('ROLE_ADMIN', 'ROLE_VENDOR', 'ROLE_AUDITOR', 'ROLE_INVENTORY_MANAGER')")
    public FinishedProductListResponse list() {
        return finishedProductService.listFinished();
    }
}
