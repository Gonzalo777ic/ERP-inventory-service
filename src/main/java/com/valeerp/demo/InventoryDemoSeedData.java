package com.valeerp.demo;

import java.math.BigDecimal;
import java.util.List;

/**
 * Fixtures literales del seed operativo de inventario. No viven en entidades.
 */
final class InventoryDemoSeedData {

    static final String STOCK_MARKER = "DEMO:STOCK-SEED";
    static final String PICKING_MARKER = "DEMO:PICKING-SEED";
    static final String PRODUCTION_MARKER = "DEMO:PRODUCTION-SEED";

    private InventoryDemoSeedData() {
    }

    record SupplierDef(String name, String taxId, String email, String phone,
                       String address, String contact) {
    }

    record WarehouseDef(String code, String name, String address, boolean main) {
    }

    record ProductSupplierDef(String sku, String supplierTaxId, String supplierProductCode,
                              String unitCost, int leadDays, boolean preferred) {
    }

    record StockLineDef(String sku, String warehouseCode, String lotNumber,
                        int quantity, String unitCost, int expirationDays) {
    }

    record PickingDef(String code, String operationType, String sourceWarehouseCode,
                      String destinationWarehouseCode, String notes, String sku,
                      int quantity, String lotNumber) {
    }

    record ProductionDef(int cycle, long clientId, String observations,
                         List<ProductionLineDef> lines) {
    }

    record ProductionLineDef(String sku, String plannedQty) {
    }

    static List<SupplierDef> suppliers() {
        return List.of(
                new SupplierDef("Tech Global Distributors S.A.", "20512345678",
                        "contacto@techglobal.com", "987654321", "Av. Central 123", "Javier Pérez"),
                new SupplierDef("Componentes Rápidos SAC", "20498765432",
                        "ventas@rapidos.com", "912345678", "Calle Falsa 45", "Luisa Gómez"),
                new SupplierDef("Insumos Eléctricos del Norte", "20555555555",
                        "norte@insumos.com", "999888777", "Jr. Trujillo 200", "Carlos Ruiz"),
                new SupplierDef("Andes Networking SAC", "20611112222",
                        "pedidos@andesnet.pe", "981112233", "Av. Argentina 890", "María Soto"),
                new SupplierDef("Lima Print Supplies EIRL", "20633334444",
                        "ventas@limaprint.pe", "954443322", "Jr. Camaná 450", "Pedro Núñez")
        );
    }

    static List<WarehouseDef> warehouses() {
        return List.of(
                new WarehouseDef("MAIN", "Almacén Principal", "Av. Los Tulipanes 100", true),
                new WarehouseDef("STORE", "Tienda Central", "Jr. Unión 500", false),
                new WarehouseDef("TRANSIT", "Tránsito / Staging", "Av. Industrial 12", false)
        );
    }

    static List<ProductSupplierDef> productSuppliers() {
        return List.of(
                new ProductSupplierDef("NB-I5-8-256", "20512345678", "TG-NB-I5", "1450.00", 7, true),
                new ProductSupplierDef("NB-I7-16-512", "20512345678", "TG-NB-I7", "2200.00", 10, true),
                new ProductSupplierDef("NB-I7-16-512", "20498765432", "RAP-NB-I7", "2280.00", 5, false),
                new ProductSupplierDef("MON-27-QHD", "20512345678", "TG-MON-27", "620.00", 8, true),
                new ProductSupplierDef("MON-32-CURV", "20498765432", "RAP-MON-32", "850.00", 6, true),
                new ProductSupplierDef("SSD-1T-NVME", "20555555555", "NOR-SSD-1T", "310.00", 4, true),
                new ProductSupplierDef("RAM-16-DDR4", "20555555555", "NOR-RAM-16", "160.00", 3, true),
                new ProductSupplierDef("CBL-CAT6-M", "20611112222", "AND-CAT6", "1.10", 2, true),
                new ProductSupplierDef("SW-24P-GIGA", "20611112222", "AND-SW24", "420.00", 9, true),
                new ProductSupplierDef("PRT-LASER-A4", "20633334444", "LP-PRT-A4", "560.00", 12, true),
                new ProductSupplierDef("TONER-BK-STD", "20633334444", "LP-TON-BK", "120.00", 5, true),
                new ProductSupplierDef("UPS-1KVA", "20512345678", "TG-UPS-1K", "480.00", 14, true)
        );
    }

    static List<StockLineDef> stockLines() {
        return List.of(
                new StockLineDef("NB-I5-8-256", "MAIN", "LOT-NB-I5-A", 12, "1450.00", 0),
                new StockLineDef("NB-I7-16-512", "MAIN", "LOT-NB-I7-A", 6, "2200.00", 0),
                new StockLineDef("NB-R5-16-512", "MAIN", "LOT-NB-R5-A", 4, "1900.00", 0),
                new StockLineDef("MON-24-FHD", "MAIN", "LOT-MON-24-A", 20, "300.00", 0),
                new StockLineDef("MON-27-QHD", "MAIN", "LOT-MON-27-A", 10, "620.00", 0),
                new StockLineDef("MON-32-CURV", "STORE", "LOT-MON-32-S", 5, "850.00", 0),
                new StockLineDef("KB-MX-KEYS", "MAIN", "LOT-KB-MX-A", 25, "250.00", 0),
                new StockLineDef("MS-MX-MASTER", "MAIN", "LOT-MS-MX-A", 30, "220.00", 0),
                new StockLineDef("SSD-500-NVME", "MAIN", "LOT-SSD-500-A", 40, "180.00", 0),
                new StockLineDef("SSD-1T-NVME", "MAIN", "LOT-SSD-1T-A", 22, "310.00", 0),
                new StockLineDef("RAM-8-DDR4", "MAIN", "LOT-RAM-8-A", 50, "90.00", 0),
                new StockLineDef("RAM-16-DDR4", "MAIN", "LOT-RAM-16-A", 35, "160.00", 0),
                new StockLineDef("CBL-CAT6-M", "MAIN", "LOT-CAT6-A", 500, "1.10", 0),
                new StockLineDef("SW-8P-GIGA", "MAIN", "LOT-SW8-A", 18, "80.00", 0),
                new StockLineDef("SW-24P-GIGA", "MAIN", "LOT-SW24-A", 6, "420.00", 0),
                new StockLineDef("RT-AX1800", "STORE", "LOT-RT-AX-S", 8, "170.00", 0),
                new StockLineDef("PRT-LASER-A4", "MAIN", "LOT-PRT-A4-A", 4, "560.00", 0),
                new StockLineDef("TONER-BK-STD", "MAIN", "LOT-TON-BK-A", 28, "120.00", 365),
                new StockLineDef("PAPER-A4-500", "STORE", "LOT-PAPER-S", 60, "18.00", 0),
                new StockLineDef("UPS-1KVA", "MAIN", "LOT-UPS-1K-A", 5, "480.00", 0),
                new StockLineDef("CONS-ALCOHOL", "MAIN", "LOT-ALC-A", 24, "22.00", 180),
                new StockLineDef("TOOL-CRIMP", "MAIN", "LOT-CRIMP-A", 8, "55.00", 0),
                new StockLineDef("NB-I5-8-256", "STORE", "LOT-NB-I5-S", 3, "1450.00", 0),
                new StockLineDef("KB-MX-KEYS", "STORE", "LOT-KB-MX-S", 6, "250.00", 0)
        );
    }

    static List<PickingDef> pickings() {
        return List.of(
                new PickingDef("PK-DEMO-TRF-01", "INTERNAL_TRANSFER", "MAIN", "STORE",
                        PICKING_MARKER + " transferencia demo", "KB-MX-KEYS", 2, "LOT-KB-MX-A"),
                new PickingDef("PK-DEMO-DEL-01", "DELIVERY", "MAIN", null,
                        PICKING_MARKER + " entrega demo", "SSD-500-NVME", 3, "LOT-SSD-500-A"),
                new PickingDef("PK-DEMO-ADJ-01", "ADJUSTMENT", "MAIN", null,
                        PICKING_MARKER + " ajuste demo", "RAM-8-DDR4", 1, "LOT-RAM-8-A")
        );
    }

    static List<ProductionDef> productionOrders() {
        return List.of(
                new ProductionDef(1, 1L, PRODUCTION_MARKER + " ensamble PC oficina",
                        List.of(
                                new ProductionLineDef("SVC-INST-PC", "5.00"),
                                new ProductionLineDef("CASE-ATX-M", "5.00"),
                                new ProductionLineDef("PSU-650W", "5.00")
                        )),
                new ProductionDef(2, 1L, PRODUCTION_MARKER + " kit red pyme",
                        List.of(
                                new ProductionLineDef("SW-8P-GIGA", "10.00"),
                                new ProductionLineDef("PATCH-CAT6-1", "40.00"),
                                new ProductionLineDef("SVC-NET-CFG", "10.00")
                        ))
        );
    }

    static BigDecimal money(String raw) {
        return new BigDecimal(raw);
    }
}
