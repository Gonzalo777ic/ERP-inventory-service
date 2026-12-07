package com.valeerp.mrp;

import com.valeerp.mrp.MrpReplenishmentDtos.PlanRequest;
import com.valeerp.mrp.MrpReplenishmentDtos.PlanResponse;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/mrp/replenishment")
public class MrpReplenishmentController {

    private final MrpReplenishmentService replenishmentService;

    public MrpReplenishmentController(MrpReplenishmentService replenishmentService) {
        this.replenishmentService = replenishmentService;
    }

    @PostMapping("/plan")
    @PreAuthorize("hasAnyAuthority('ROLE_ADMIN', 'ROLE_VENDOR', 'ROLE_AUDITOR', 'ROLE_INVENTORY_MANAGER')")
    public PlanResponse plan(@Valid @RequestBody PlanRequest request) {
        return replenishmentService.plan(request);
    }
}
