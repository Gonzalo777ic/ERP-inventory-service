package com.valeerp.production;

import com.valeerp.kernel.DomainException;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.math.RoundingMode;

@Entity
@Table(name = "production_order_lines")
public class ProductionOrderLine {

    private static final int SCALE = 2;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "production_order_id", nullable = false)
    private ProductionOrder productionOrder;

    @Column(name = "product_id", nullable = false)
    private Long productId;

    @Column(name = "product_sku", nullable = false, length = 64)
    private String productSku;

    @Column(name = "product_name", nullable = false, length = 200)
    private String productName;

    @Column(name = "uom_name", nullable = false, length = 64)
    private String uomName;

    @Column(name = "quantity_planned", nullable = false, precision = 19, scale = 2)
    private BigDecimal quantityPlanned;

    @Column(name = "quantity_produced", nullable = false, precision = 19, scale = 2)
    private BigDecimal quantityProduced;

    @Column(name = "sales_order_ref", length = 64)
    private String salesOrderRef;

    protected ProductionOrderLine() {
    }

    static ProductionOrderLine plan(ProductionOrder order,
                                    Long productId,
                                    String productSku,
                                    String productName,
                                    String uomName,
                                    BigDecimal quantityPlanned,
                                    String salesOrderRef) {
        if (productId == null) {
            throw new DomainException("El producto es obligatorio");
        }
        requireText(productSku, "El código del producto es obligatorio");
        requireText(productName, "La descripción del producto es obligatoria");
        requireText(uomName, "La unidad de medida es obligatoria");
        BigDecimal planned = requirePositive(quantityPlanned, "La cantidad a producir debe ser positiva");

        ProductionOrderLine line = new ProductionOrderLine();
        line.productionOrder = order;
        line.productId = productId;
        line.productSku = productSku.trim();
        line.productName = productName.trim();
        line.uomName = uomName.trim();
        line.quantityPlanned = planned;
        line.quantityProduced = BigDecimal.ZERO.setScale(SCALE, RoundingMode.HALF_UP);
        line.salesOrderRef = blankToNull(salesOrderRef);
        return line;
    }

    void rewriteQuantity(BigDecimal quantityPlanned) {
        this.quantityPlanned = requirePositive(quantityPlanned, "La cantidad a producir debe ser positiva");
    }

    private static BigDecimal requirePositive(BigDecimal value, String message) {
        if (value == null || value.compareTo(BigDecimal.ZERO) <= 0) {
            throw new DomainException(message);
        }
        return value.setScale(SCALE, RoundingMode.HALF_UP);
    }

    private static void requireText(String value, String message) {
        if (value == null || value.isBlank()) {
            throw new DomainException(message);
        }
    }

    private static String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }

    public Long getId() {
        return id;
    }

    public Long getProductId() {
        return productId;
    }

    public String getProductSku() {
        return productSku;
    }

    public String getProductName() {
        return productName;
    }

    public String getUomName() {
        return uomName;
    }

    public BigDecimal getQuantityPlanned() {
        return quantityPlanned;
    }

    public BigDecimal getQuantityProduced() {
        return quantityProduced;
    }

    public String getSalesOrderRef() {
        return salesOrderRef;
    }
}
