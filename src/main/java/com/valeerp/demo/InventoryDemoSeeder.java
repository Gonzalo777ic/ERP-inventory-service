package com.valeerp.demo;

import com.valeerp.demo.InventoryDemoSeedData.PickingDef;
import com.valeerp.demo.InventoryDemoSeedData.ProductSupplierDef;
import com.valeerp.demo.InventoryDemoSeedData.ProductionDef;
import com.valeerp.demo.InventoryDemoSeedData.ProductionLineDef;
import com.valeerp.demo.InventoryDemoSeedData.StockLineDef;
import com.valeerp.demo.InventoryDemoSeedData.SupplierDef;
import com.valeerp.demo.InventoryDemoSeedData.WarehouseDef;
import com.valeerp.inventory.OperationType;
import com.valeerp.inventory.StockService;
import com.valeerp.inventory.location.InternalLocationService;
import com.valeerp.inventory.picking.Picking;
import com.valeerp.inventory.picking.PickingRepository;
import com.valeerp.inventory.service.model.InventoryBookRefs;
import com.valeerp.inventory.service.model.Product;
import com.valeerp.inventory.service.model.ProductSupplier;
import com.valeerp.inventory.service.model.Supplier;
import com.valeerp.inventory.service.model.Warehouse;
import com.valeerp.inventory.service.model.UnitOfMeasure;
import com.valeerp.inventory.service.repository.InventoryMovementRepository;
import com.valeerp.inventory.service.repository.ProductRepository;
import com.valeerp.inventory.service.repository.ProductSupplierRepository;
import com.valeerp.inventory.service.repository.SupplierRepository;
import com.valeerp.inventory.service.repository.UnitOfMeasureRepository;
import com.valeerp.inventory.service.repository.WarehouseRepository;
import com.valeerp.kernel.Money;
import com.valeerp.production.ProductionCycle;
import com.valeerp.production.ProductionOrder;
import com.valeerp.production.ProductionOrderRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;

/**
 * Seed operativo completo: proveedores, almacenes, vínculos, stock, pickings y OP.
 * Activar: {@code valeerp.demo.seed.enabled=true}. Requiere catálogo (valeerp.catalog.seed).
 */
@Component
@Order(150)
@ConditionalOnProperty(prefix = "valeerp.demo.seed", name = "enabled", havingValue = "true")
public class InventoryDemoSeeder implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(InventoryDemoSeeder.class);

    private final DemoSeedProperties properties;
    private final SupplierRepository supplierRepository;
    private final WarehouseRepository warehouseRepository;
    private final ProductRepository productRepository;
    private final ProductSupplierRepository productSupplierRepository;
    private final UnitOfMeasureRepository unitOfMeasureRepository;
    private final InventoryMovementRepository movementRepository;
    private final PickingRepository pickingRepository;
    private final ProductionOrderRepository productionOrderRepository;
    private final InternalLocationService locationService;
    private final StockService stockService;
    private final Clock clock;

    public InventoryDemoSeeder(DemoSeedProperties properties,
                               SupplierRepository supplierRepository,
                               WarehouseRepository warehouseRepository,
                               ProductRepository productRepository,
                               ProductSupplierRepository productSupplierRepository,
                               UnitOfMeasureRepository unitOfMeasureRepository,
                               InventoryMovementRepository movementRepository,
                               PickingRepository pickingRepository,
                               ProductionOrderRepository productionOrderRepository,
                               InternalLocationService locationService,
                               StockService stockService,
                               Clock clock) {
        this.properties = properties;
        this.supplierRepository = supplierRepository;
        this.warehouseRepository = warehouseRepository;
        this.productRepository = productRepository;
        this.productSupplierRepository = productSupplierRepository;
        this.unitOfMeasureRepository = unitOfMeasureRepository;
        this.movementRepository = movementRepository;
        this.pickingRepository = pickingRepository;
        this.productionOrderRepository = productionOrderRepository;
        this.locationService = locationService;
        this.stockService = stockService;
        this.clock = clock;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        if (productRepository.count() == 0) {
            log.warn("InventoryDemoSeeder omitido: no hay productos (active valeerp.catalog.seed.enabled)");
            return;
        }
        log.info("InventoryDemoSeeder: iniciando seed operativo companyId={}", properties.getCompanyId());
        Map<String, Supplier> suppliers = seedSuppliers();
        Map<String, Warehouse> warehouses = seedWarehouses();
        int links = seedProductSuppliers(suppliers);
        int stockMoves = seedStock(warehouses);
        int pickings = seedPickings(warehouses);
        int orders = seedProduction();
        log.info("InventoryDemoSeeder listo: suppliers={}, warehouses={}, productLinks={}, stockMoves={}, pickings={}, production={}",
                suppliers.size(), warehouses.size(), links, stockMoves, pickings, orders);
    }

    private Map<String, Supplier> seedSuppliers() {
        Map<String, Supplier> byTax = new HashMap<>();
        for (SupplierDef def : InventoryDemoSeedData.suppliers()) {
            Supplier saved = supplierRepository.findByTaxId(def.taxId())
                    .orElseGet(() -> supplierRepository.save(Supplier.registered(
                            def.name(), def.taxId(), def.email(), def.phone(), def.address(), def.contact())));
            byTax.put(saved.getTaxId(), saved);
        }
        return byTax;
    }

    private Map<String, Warehouse> seedWarehouses() {
        Long companyId = properties.getCompanyId();
        Map<String, Warehouse> byCode = new HashMap<>();
        for (WarehouseDef def : InventoryDemoSeedData.warehouses()) {
            Warehouse saved = warehouseRepository.findByCompanyIdAndCode(companyId, def.code())
                    .orElseGet(() -> {
                        Warehouse created = warehouseRepository.save(Warehouse.open(
                                companyId, null, def.code(), def.name(), def.address(), def.main()));
                        locationService.ensureDefaultsForWarehouse(created.getId());
                        return created;
                    });
            locationService.ensureDefaultsForWarehouse(saved.getId());
            byCode.put(saved.getCode(), saved);
        }
        return byCode;
    }

    private int seedProductSuppliers(Map<String, Supplier> suppliers) {
        int created = 0;
        for (ProductSupplierDef def : InventoryDemoSeedData.productSuppliers()) {
            Product product = productRepository.findBySku(def.sku().toUpperCase()).orElse(null);
            Supplier supplier = suppliers.get(def.supplierTaxId());
            if (product == null || supplier == null) {
                continue;
            }
            ProductSupplier.ProductSupplierId id =
                    new ProductSupplier.ProductSupplierId(product.getId(), supplier.getId());
            if (productSupplierRepository.existsById(id)) {
                continue;
            }
            productSupplierRepository.save(new ProductSupplier(
                    product.getId(),
                    supplier.getId(),
                    def.supplierProductCode(),
                    Money.pen(InventoryDemoSeedData.money(def.unitCost())),
                    def.leadDays(),
                    def.preferred(),
                    true
            ));
            created++;
        }
        return created;
    }

    private int seedStock(Map<String, Warehouse> warehouses) {
        boolean already = movementRepository.findAll().stream()
                .anyMatch(m -> InventoryDemoSeedData.STOCK_MARKER.equals(m.getReason()));
        if (already) {
            log.info("Stock demo ya presente ({}); omitiendo recepción", InventoryDemoSeedData.STOCK_MARKER);
            return 0;
        }
        int moves = 0;
        for (StockLineDef line : InventoryDemoSeedData.stockLines()) {
            Product product = productRepository.findBySku(line.sku().toUpperCase()).orElse(null);
            Warehouse warehouse = warehouses.get(line.warehouseCode());
            if (product == null || warehouse == null) {
                continue;
            }
            LocalDate expiration = line.expirationDays() > 0
                    ? LocalDate.now(clock).plusDays(line.expirationDays())
                    : null;
            stockService.receive(
                    product.getId(),
                    warehouse.getId(),
                    null,
                    line.lotNumber(),
                    null,
                    line.quantity(),
                    Money.pen(InventoryDemoSeedData.money(line.unitCost())),
                    OperationType.RECEIPT,
                    null,
                    InventoryBookRefs.DEMO_SEED,
                    InventoryDemoSeedData.STOCK_MARKER,
                    expiration
            );
            moves++;
        }
        return moves;
    }

    private int seedPickings(Map<String, Warehouse> warehouses) {
        Long companyId = properties.getCompanyId();
        Instant when = Instant.now(clock);
        int created = 0;
        for (PickingDef def : InventoryDemoSeedData.pickings()) {
            if (pickingRepository.existsByCompanyIdAndCode(companyId, def.code())) {
                continue;
            }
            Product product = productRepository.findBySku(def.sku().toUpperCase()).orElse(null);
            Warehouse source = warehouses.get(def.sourceWarehouseCode());
            if (product == null || source == null) {
                continue;
            }
            Long destinationId = null;
            if (def.destinationWarehouseCode() != null) {
                Warehouse destination = warehouses.get(def.destinationWarehouseCode());
                if (destination == null) {
                    continue;
                }
                destinationId = destination.getId();
            }
            OperationType type = OperationType.valueOf(def.operationType());
            Picking picking = Picking.draft(
                    companyId, def.code(), type, source.getId(), destinationId,
                    def.notes(), properties.getActor(), when);
            picking.addLine(product.getId(), def.quantity(), null, def.lotNumber(), null, null, null);
            pickingRepository.save(picking);
            created++;
        }
        return created;
    }

    private int seedProduction() {
        boolean already = productionOrderRepository.findAll().stream()
                .anyMatch(o -> o.getObservations() != null
                        && o.getObservations().startsWith(InventoryDemoSeedData.PRODUCTION_MARKER));
        if (already) {
            return 0;
        }
        Instant when = Instant.now(clock);
        int created = 0;
        for (ProductionDef def : InventoryDemoSeedData.productionOrders()) {
            ProductionOrder order = ProductionOrder.draft(
                    properties.getCompanyId(),
                    ProductionCycle.require(def.cycle()),
                    def.clientId(),
                    def.observations(),
                    when
            );
            for (ProductionLineDef line : def.lines()) {
                Product product = productRepository.findBySku(line.sku().toUpperCase()).orElse(null);
                if (product == null) {
                    continue;
                }
                String uomName = unitOfMeasureRepository.findById(product.getUnitOfMeasureId())
                        .map(UnitOfMeasure::getName)
                        .orElse("Unidad");
                order.addProduct(
                        product.getId(),
                        product.getSku(),
                        product.getName(),
                        uomName,
                        new BigDecimal(line.plannedQty()),
                        null
                );
            }
            if (!order.getLines().isEmpty()) {
                productionOrderRepository.save(order);
                created++;
            }
        }
        return created;
    }
}
