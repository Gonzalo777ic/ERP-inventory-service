package com.valeerp.mrp;

import com.valeerp.inventory.service.model.Product;
import com.valeerp.inventory.service.repository.InventoryItemRepository;
import com.valeerp.inventory.service.repository.ProductRepository;
import com.valeerp.kernel.DomainException;
import com.valeerp.mrp.BomDtos.ExplosionLineResponse;
import com.valeerp.mrp.BomDtos.ExplosionResponse;
import com.valeerp.mrp.MrpReplenishmentDtos.ComponentWearLine;
import com.valeerp.mrp.MrpReplenishmentDtos.FinishedDemandRequest;
import com.valeerp.mrp.MrpReplenishmentDtos.FinishedPlanLine;
import com.valeerp.mrp.MrpReplenishmentDtos.PlanRequest;
import com.valeerp.mrp.MrpReplenishmentDtos.PlanResponse;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Explota recetas activas según demanda proyectada y calcula desgaste / faltante a reponer.
 */
@Service
public class MrpReplenishmentService {

    private final BomService bomService;
    private final BomRepository bomRepository;
    private final ProductRepository productRepository;
    private final InventoryItemRepository inventoryItemRepository;

    public MrpReplenishmentService(BomService bomService,
                                  BomRepository bomRepository,
                                  ProductRepository productRepository,
                                  InventoryItemRepository inventoryItemRepository) {
        this.bomService = bomService;
        this.bomRepository = bomRepository;
        this.productRepository = productRepository;
        this.inventoryItemRepository = inventoryItemRepository;
    }

    @Transactional(readOnly = true)
    public PlanResponse plan(PlanRequest request) {
        List<FinishedPlanLine> finished = new ArrayList<>();
        Map<Long, Integer> componentTotals = new LinkedHashMap<>();

        for (FinishedDemandRequest demand : request.finishedDemands()) {
            Product product = productRepository.findById(demand.productId())
                    .orElseThrow(() -> new DomainException("Producto no encontrado: " + demand.productId()));
            List<BillOfMaterials> actives = bomRepository.findActiveByProductId(product.getId());
            if (actives.isEmpty() || demand.projectedQuantity() <= 0) {
                finished.add(new FinishedPlanLine(
                        product.getId(), product.getSku(), product.getName(),
                        null, null, demand.projectedQuantity(), false
                ));
                continue;
            }
            BillOfMaterials bom = actives.get(0);
            ExplosionResponse explosion = bomService.explode(bom.getId(), demand.projectedQuantity());
            for (ExplosionLineResponse leaf : explosion.components()) {
                componentTotals.merge(leaf.componentProductId(), leaf.quantity(), Integer::sum);
            }
            finished.add(new FinishedPlanLine(
                    product.getId(),
                    product.getSku(),
                    product.getName(),
                    bom.getId(),
                    bom.getCode(),
                    demand.projectedQuantity(),
                    true
            ));
        }

        List<ComponentWearLine> components = new ArrayList<>();
        for (Map.Entry<Long, Integer> entry : componentTotals.entrySet()) {
            Product component = productRepository.findById(entry.getKey())
                    .orElseThrow(() -> new DomainException("Componente no encontrado: " + entry.getKey()));
            Integer onHand = inventoryItemRepository.calculateTotalStockByProductId(component.getId());
            int stock = onHand == null ? 0 : onHand;
            int required = entry.getValue();
            int shortage = Math.max(0, required - stock);
            components.add(new ComponentWearLine(
                    component.getId(),
                    component.getSku(),
                    component.getName(),
                    required,
                    stock,
                    shortage
            ));
        }

        return new PlanResponse(MrpPlanningPolicy.SALES_LOOKBACK_MONTHS, finished, components);
    }
}
