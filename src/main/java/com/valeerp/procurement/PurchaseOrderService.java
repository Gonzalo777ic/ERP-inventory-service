package com.valeerp.procurement;

import com.valeerp.inventory.service.model.Product;
import com.valeerp.inventory.service.model.PurchaseOrder;
import com.valeerp.inventory.service.model.PurchaseOrderDetail;
import com.valeerp.inventory.service.model.Supplier;
import com.valeerp.inventory.service.model.Warehouse;
import com.valeerp.inventory.service.repository.InventoryMovementRepository;
import com.valeerp.inventory.service.repository.ProductRepository;
import com.valeerp.inventory.service.repository.PurchaseOrderRepository;
import com.valeerp.inventory.service.repository.SupplierRepository;
import com.valeerp.inventory.service.repository.WarehouseRepository;
import com.valeerp.kernel.DomainException;
import com.valeerp.procurement.PurchaseOrderDtos.CreatePurchaseOrderRequest;
import com.valeerp.procurement.PurchaseOrderDtos.HeaderRequest;
import com.valeerp.procurement.PurchaseOrderDtos.LineRequest;
import com.valeerp.procurement.PurchaseOrderDtos.PurchaseOrderLineResponse;
import com.valeerp.procurement.PurchaseOrderDtos.PurchaseOrderResponse;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
public class PurchaseOrderService {

    private final PurchaseOrderRepository purchaseOrderRepository;
    private final SupplierRepository supplierRepository;
    private final ProductRepository productRepository;
    private final WarehouseRepository warehouseRepository;
    private final ProcurementProperties procurementProperties;
    private final PurchaseReceiptService purchaseReceiptService;
    private final BusinessUnitService businessUnitService;
    private final PurchaseCatalogService purchaseCatalogService;
    private final InventoryMovementRepository inventoryMovementRepository;
    private final VendorBillRepository vendorBillRepository;

    public PurchaseOrderService(
            PurchaseOrderRepository purchaseOrderRepository,
            SupplierRepository supplierRepository,
            ProductRepository productRepository,
            WarehouseRepository warehouseRepository,
            ProcurementProperties procurementProperties,
            PurchaseReceiptService purchaseReceiptService,
            BusinessUnitService businessUnitService,
            PurchaseCatalogService purchaseCatalogService,
            InventoryMovementRepository inventoryMovementRepository,
            VendorBillRepository vendorBillRepository
    ) {
        this.purchaseOrderRepository = purchaseOrderRepository;
        this.supplierRepository = supplierRepository;
        this.productRepository = productRepository;
        this.warehouseRepository = warehouseRepository;
        this.procurementProperties = procurementProperties;
        this.purchaseReceiptService = purchaseReceiptService;
        this.businessUnitService = businessUnitService;
        this.purchaseCatalogService = purchaseCatalogService;
        this.inventoryMovementRepository = inventoryMovementRepository;
        this.vendorBillRepository = vendorBillRepository;
    }

    @Transactional(readOnly = true)
    public PurchaseOrderResponse get(Long id) { return toResponse(requireOrder(id)); }

    @Transactional(readOnly = true)
    public List<PurchaseOrderResponse> list() {
        return purchaseOrderRepository.findAllWithSupplierAndDetailsAndProducts().stream().map(this::toResponse).toList();
    }

    @Transactional
    public PurchaseOrderResponse create(CreatePurchaseOrderRequest request) {
        HeaderRequest header = request.header();
        Supplier supplier = requireSupplier(header.supplierId());
        PurchaseOrder order = PurchaseOrder.draft(supplier, header.orderDate(), header.deliveryDate());
        applyHeader(order, supplier, header);
        order.replaceDetails(lines(order, request.lines(), header.orderDate()));
        return toResponse(purchaseOrderRepository.save(order));
    }

    @Transactional
    public PurchaseOrderResponse update(Long id, CreatePurchaseOrderRequest request) {
        PurchaseOrder order = requireOrder(id);
        HeaderRequest header = request.header();
        Supplier supplier = requireSupplier(header.supplierId());
        order.setSupplier(supplier);
        order.setOrderDate(header.orderDate());
        order.setDeliveryDate(header.deliveryDate());
        applyHeader(order, supplier, header);
        order.replaceDetails(lines(order, request.lines(), header.orderDate()));
        return toResponse(purchaseOrderRepository.save(order));
    }

    @Transactional public PurchaseOrderResponse submit(Long id) { PurchaseOrder order = requireOrder(id); order.submit(procurementProperties.approvalThreshold()); return toResponse(purchaseOrderRepository.save(order)); }
    @Transactional public PurchaseOrderResponse approve(Long id) { PurchaseOrder order = requireOrder(id); order.approve(); return toResponse(purchaseOrderRepository.save(order)); }
    @Transactional public PurchaseOrderResponse rejectApproval(Long id) { PurchaseOrder order = requireOrder(id); order.rejectApproval(); return toResponse(purchaseOrderRepository.save(order)); }
    @Transactional public PurchaseOrderResponse cancel(Long id) { PurchaseOrder order = requireOrder(id); order.cancelOpen(); return toResponse(purchaseOrderRepository.save(order)); }
    @Transactional public PurchaseOrderResponse receive(Long id, PurchaseOrderDtos.ReceivePurchaseOrderRequest request) { return toResponse(purchaseReceiptService.receive(id, request)); }
    @Transactional
    public PurchaseOrderResponse reopenDraft(Long id) {
        PurchaseOrder order = requireOrder(id);
        if (!inventoryMovementRepository.findByReferenceServiceAndReferenceId("PROCUREMENT", id).isEmpty()) {
            throw new DomainException("No se puede volver a borrador: la orden ya generó stock");
        }
        if (!vendorBillRepository.findByPurchaseOrderId(id).isEmpty()) {
            throw new DomainException("No se puede volver a borrador: la orden ya tiene factura vinculada");
        }
        order.reopenDraft();
        return toResponse(purchaseOrderRepository.save(order));
    }

    private void applyHeader(PurchaseOrder order, Supplier supplier, HeaderRequest header) {
        businessUnitService.require(header.businessUnitId());
        purchaseCatalogService.requirePaymentTerm(header.paymentTermId());
        purchaseCatalogService.requireVoucher(header.voucherTypeId());
        purchaseCatalogService.requireReceiptCondition(header.receiptConditionId());
        Warehouse warehouse = warehouseRepository.findById(header.receiptWarehouseId())
                .orElseThrow(() -> new DomainException("Almacén de recepción no encontrado"));
        if (!warehouse.getCompanyId().equals(header.legalEntityId())) {
            throw new DomainException("El almacén de recepción no pertenece a la empresa");
        }
        order.describeHeader(
                header.legalEntityId(),
                PurchaseOrderType.require(header.orderType()),
                PurchaseOrderSubtype.OC,
                header.businessUnitId(),
                header.receiptWarehouseId(),
                PurchaseReceptionMethod.require(header.receptionMethod()),
                header.receiptConditionId(),
                header.voucherTypeId(),
                header.paymentTermId(),
                header.taxRateId(),
                header.contact(),
                header.phone(),
                header.deliveryTimeLabel(),
                header.language(),
                header.reference(),
                header.economicConditions(),
                header.supplierAddress() == null || header.supplierAddress().isBlank() ? supplier.getAddress() : header.supplierAddress(),
                header.receiptAddress() == null || header.receiptAddress().isBlank() ? warehouse.getLocationAddress() : header.receiptAddress(),
                header.observations()
        );
    }

    private List<PurchaseOrderDetail> lines(PurchaseOrder order, List<LineRequest> requests, java.time.LocalDate orderDate) {
        List<PurchaseOrderDetail> details = new ArrayList<>();
        for (LineRequest line : requests) {
            Product product = productRepository.findById(line.productId()).orElseThrow(() -> new DomainException("Producto no existe: " + line.productId()));
            PurchaseOrderDetail detail = new PurchaseOrderDetail();
            detail.setPurchaseOrder(order);
            detail.setProduct(product);
            detail.setQuantity(line.quantity());
            detail.setReceivedQuantity(0);
            detail.setUnitCost(line.unitCost());
            detail.setLeadTimeDays(line.leadTimeDays());
            detail.setPromisedDeliveryDate(line.promisedDeliveryDate() != null ? line.promisedDeliveryDate() : (line.leadTimeDays() == null ? null : orderDate.plusDays(line.leadTimeDays())));
            details.add(detail);
        }
        return details;
    }

    private Supplier requireSupplier(Long id) { return supplierRepository.findById(id).orElseThrow(() -> new DomainException("Proveedor no existe")); }

    private PurchaseOrder requireOrder(Long id) {
        return purchaseOrderRepository.findByIdWithDetailsAndSupplier(id).orElseThrow(() -> new DomainException("Orden de compra no encontrada"));
    }

    private PurchaseOrderResponse toResponse(PurchaseOrder order) {
        List<PurchaseOrderLineResponse> lines = new ArrayList<>();
        if (order.getDetails() != null) for (PurchaseOrderDetail detail : order.getDetails()) {
            lines.add(new PurchaseOrderLineResponse(
                    detail.getId(),
                    detail.getProduct() == null ? null : detail.getProduct().getId(),
                    detail.getProduct() == null ? null : detail.getProduct().getName(),
                    detail.getQuantity(),
                    detail.getReceivedQuantity(),
                    detail.residualQuantity(),
                    detail.getUnitCost(),
                    detail.getLeadTimeDays(),
                    detail.getPromisedDeliveryDate()));
        }
        return new PurchaseOrderResponse(
                order.getId(),
                order.getLegalEntityId(),
                order.getSupplier() == null ? null : order.getSupplier().getId(),
                order.getSupplier() == null ? null : order.getSupplier().getName(),
                order.getOrderDate(),
                order.getDeliveryDate(),
                order.getOrderType() == null ? null : order.getOrderType().name(),
                order.getOrderSubtype() == null ? null : order.getOrderSubtype().name(),
                order.getBusinessUnitId(),
                order.getReceiptWarehouseId(),
                order.getReceptionMethod() == null ? null : order.getReceptionMethod().name(),
                order.getReceiptConditionId(),
                order.getVoucherTypeId(),
                order.getPaymentTermId(),
                order.getTaxRateId(),
                order.getContact(),
                order.getPhone(),
                order.getDeliveryTimeLabel(),
                order.getLanguage(),
                order.getReference(),
                order.getEconomicConditions(),
                order.getSupplierAddress(),
                order.getReceiptAddress(),
                order.getObservations(),
                order.getTotalAmount(),
                order.getStatus() == null ? null : order.getStatus().name(),
                order.totalResidualQuantity(),
                lines);
    }
}
