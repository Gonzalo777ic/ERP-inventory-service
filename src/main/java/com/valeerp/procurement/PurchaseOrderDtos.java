package com.valeerp.procurement;

import com.valeerp.kernel.Money;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.time.LocalDate;
import java.util.List;

public final class PurchaseOrderDtos {

    private PurchaseOrderDtos() {}

    public record LineRequest(
            @NotNull Long productId,
            @NotNull @Positive Integer quantity,
            @NotNull Money unitCost,
            Integer leadTimeDays,
            LocalDate promisedDeliveryDate
    ) {}

    public record HeaderRequest(
            @NotNull Long legalEntityId,
            @NotNull Long supplierId,
            @NotNull LocalDate orderDate,
            @NotNull LocalDate deliveryDate,
            @NotBlank String orderType,
            @NotBlank String orderSubtype,
            @NotNull Long businessUnitId,
            @NotNull Long receiptWarehouseId,
            @NotBlank String receptionMethod,
            @NotNull Long receiptConditionId,
            @NotNull Long voucherTypeId,
            @NotNull Long paymentTermId,
            @NotNull Long taxRateId,
            String contact,
            String phone,
            String deliveryTimeLabel,
            String language,
            String reference,
            String economicConditions,
            String supplierAddress,
            String receiptAddress,
            String observations
    ) {}

    public record CreatePurchaseOrderRequest(
            @Valid @NotNull HeaderRequest header,
            @NotEmpty @Valid List<LineRequest> lines
    ) {}

    public record ReceiptLineRequest(@NotNull Long detailId, @NotNull @Positive Integer quantity) {}
    public record ReceivePurchaseOrderRequest(
            @NotNull Long warehouseId,
            List<@Valid ReceiptLineRequest> lines,
            LocalDate operationDate,
            String accountingPeriod,
            String localName,
            String documentType,
            String documentSeries,
            String documentNumber,
            String observations
    ) {}

    public record PurchaseOrderLineResponse(
            Long id,
            Long productId,
            String productName,
            Integer quantity,
            Integer receivedQuantity,
            Integer residualQuantity,
            Money unitCost,
            Integer leadTimeDays,
            LocalDate promisedDeliveryDate
    ) {}

    public record PurchaseOrderResponse(
            Long id,
            Long legalEntityId,
            Long supplierId,
            String supplierName,
            LocalDate orderDate,
            LocalDate deliveryDate,
            String orderType,
            String orderSubtype,
            Long businessUnitId,
            Long receiptWarehouseId,
            String receptionMethod,
            Long receiptConditionId,
            Long voucherTypeId,
            Long paymentTermId,
            Long taxRateId,
            String contact,
            String phone,
            String deliveryTimeLabel,
            String language,
            String reference,
            String economicConditions,
            String supplierAddress,
            String receiptAddress,
            String observations,
            Money totalAmount,
            String status,
            Integer totalResidualQuantity,
            List<PurchaseOrderLineResponse> lines
    ) {}
}
