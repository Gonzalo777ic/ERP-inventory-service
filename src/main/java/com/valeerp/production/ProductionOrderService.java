package com.valeerp.production;

import com.valeerp.inventory.service.model.Product;
import com.valeerp.inventory.service.model.UnitOfMeasure;
import com.valeerp.inventory.service.repository.ProductRepository;
import com.valeerp.inventory.service.repository.UnitOfMeasureRepository;
import com.valeerp.kernel.DomainException;
import com.valeerp.production.ProductionOrderDtos.LineQuantityRequest;
import com.valeerp.production.ProductionOrderDtos.LineWriteRequest;
import com.valeerp.production.ProductionOrderDtos.Response;
import com.valeerp.production.ProductionOrderDtos.WriteRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.Instant;
import java.util.List;

@Service
public class ProductionOrderService {

    private final ProductionOrderRepository repository;
    private final ProductRepository productRepository;
    private final UnitOfMeasureRepository unitOfMeasureRepository;
    private final Clock clock;

    public ProductionOrderService(ProductionOrderRepository repository,
                                  ProductRepository productRepository,
                                  UnitOfMeasureRepository unitOfMeasureRepository,
                                  Clock clock) {
        this.repository = repository;
        this.productRepository = productRepository;
        this.unitOfMeasureRepository = unitOfMeasureRepository;
        this.clock = clock;
    }

    @Transactional(readOnly = true)
    public List<Response> list(Long legalEntityId) {
        List<ProductionOrder> rows = legalEntityId == null
                ? repository.findAllByOrderByCreatedAtDesc()
                : repository.findByLegalEntityIdOrderByCreatedAtDesc(legalEntityId);
        return rows.stream().map(Response::summary).toList();
    }

    @Transactional(readOnly = true)
    public Response get(Long id) {
        return Response.from(require(id));
    }

    @Transactional
    public Response create(WriteRequest request) {
        ProductionOrder order = ProductionOrder.draft(
                request.legalEntityId(),
                ProductionCycle.require(request.cycle()),
                request.clientId(),
                request.observations(),
                Instant.now(clock)
        );
        return Response.from(repository.save(order));
    }

    @Transactional
    public Response update(Long id, WriteRequest request) {
        ProductionOrder order = require(id);
        order.updateDraft(
                request.legalEntityId(),
                ProductionCycle.require(request.cycle()),
                request.clientId(),
                request.observations()
        );
        return Response.from(repository.save(order));
    }

    @Transactional
    public Response addLine(Long id, LineWriteRequest request) {
        ProductionOrder order = require(id);
        Product product = productRepository.findById(request.productId())
                .filter(row -> !row.isRetired())
                .orElseThrow(() -> new DomainException("Producto no encontrado"));
        String uomName = unitOfMeasureRepository.findById(product.getUnitOfMeasureId())
                .map(UnitOfMeasure::getName)
                .orElse("U");
        order.addProduct(
                product.getId(),
                product.getSku(),
                product.getName(),
                uomName,
                request.quantityPlanned(),
                request.salesOrderRef()
        );
        return Response.from(repository.save(order));
    }

    @Transactional
    public Response rewriteLineQuantity(Long id, Long lineId, LineQuantityRequest request) {
        ProductionOrder order = require(id);
        order.rewriteLineQuantity(lineId, request.quantityPlanned());
        return Response.from(repository.save(order));
    }

    @Transactional
    public Response removeLine(Long id, Long lineId) {
        ProductionOrder order = require(id);
        order.removeLine(lineId);
        return Response.from(repository.save(order));
    }

    @Transactional
    public Response open(Long id) {
        ProductionOrder order = require(id);
        order.open(Instant.now(clock));
        return Response.from(repository.save(order));
    }

    @Transactional
    public Response finalize(Long id) {
        ProductionOrder order = require(id);
        order.finalizeOrder(Instant.now(clock));
        return Response.from(repository.save(order));
    }

    @Transactional
    public Response cancel(Long id) {
        ProductionOrder order = require(id);
        order.cancel(Instant.now(clock));
        return Response.from(repository.save(order));
    }

    private ProductionOrder require(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new DomainException("Orden de producción no encontrada"));
    }
}
