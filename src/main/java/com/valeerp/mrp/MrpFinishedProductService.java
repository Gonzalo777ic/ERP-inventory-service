package com.valeerp.mrp;

import com.valeerp.catalog.ProductType;
import com.valeerp.inventory.service.model.Product;
import com.valeerp.inventory.service.repository.InventoryItemRepository;
import com.valeerp.inventory.service.repository.ProductRepository;
import com.valeerp.mrp.MrpFinishedProductDtos.FinishedProductListResponse;
import com.valeerp.mrp.MrpFinishedProductDtos.FinishedProductResponse;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

/**
 * Observa productos terminados (almacenables) y su receta MRP activa.
 */
@Service
public class MrpFinishedProductService {

    private final ProductRepository productRepository;
    private final BomRepository bomRepository;
    private final InventoryItemRepository inventoryItemRepository;

    public MrpFinishedProductService(ProductRepository productRepository,
                                     BomRepository bomRepository,
                                     InventoryItemRepository inventoryItemRepository) {
        this.productRepository = productRepository;
        this.bomRepository = bomRepository;
        this.inventoryItemRepository = inventoryItemRepository;
    }

    @Transactional(readOnly = true)
    public FinishedProductListResponse listFinished() {
        List<FinishedProductResponse> rows = new ArrayList<>();
        for (Product product : productRepository.findAll()) {
            if (product.isRetired()) {
                continue;
            }
            ProductType type = product.getProductType();
            if (type == ProductType.SERVICE) {
                continue;
            }
            List<BillOfMaterials> actives = bomRepository.findActiveByProductId(product.getId());
            BillOfMaterials active = actives.isEmpty() ? null : actives.get(0);
            int componentCount = 0;
            if (active != null) {
                BillOfMaterials withLines = bomRepository.findByIdWithLines(active.getId()).orElse(active);
                componentCount = withLines.getLines().size();
            }
            Integer onHand = inventoryItemRepository.calculateTotalStockByProductId(product.getId());
            rows.add(new FinishedProductResponse(
                    product.getId(),
                    product.getSku(),
                    product.getName(),
                    type == null ? ProductType.STORABLE.name() : type.name(),
                    active != null,
                    active == null ? null : active.getId(),
                    active == null ? null : active.getCode(),
                    componentCount,
                    onHand == null ? 0 : onHand
            ));
        }
        return new FinishedProductListResponse(MrpPlanningPolicy.SALES_LOOKBACK_MONTHS, rows);
    }
}
