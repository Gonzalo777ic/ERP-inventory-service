package com.valeerp.catalog.seed;

import com.valeerp.catalog.CostingMethod;
import com.valeerp.catalog.seed.CatalogSeedMasters.BrandDef;
import com.valeerp.catalog.seed.CatalogSeedMasters.CategoryDef;
import com.valeerp.catalog.seed.CatalogSeedMasters.UomDef;
import com.valeerp.catalog.seed.CatalogSeedSkuCatalog.SkuSpec;
import com.valeerp.inventory.service.model.Brand;
import com.valeerp.inventory.service.model.Category;
import com.valeerp.inventory.service.model.Product;
import com.valeerp.inventory.service.model.UnitOfMeasure;
import com.valeerp.inventory.service.repository.BrandRepository;
import com.valeerp.inventory.service.repository.CategoryRepository;
import com.valeerp.inventory.service.repository.ProductRepository;
import com.valeerp.inventory.service.repository.UnitOfMeasureRepository;
import com.valeerp.kernel.Money;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.Map;

/**
 * Seed local de catálogo (50+ SKUs). Solo corre si {@code valeerp.catalog.seed.enabled=true}.
 * Datos en {@link CatalogSeedMasters} / {@link CatalogSeedSkuCatalog}; no en entidades.
 */
@Component
@Order(100)
@ConditionalOnProperty(prefix = "valeerp.catalog.seed", name = "enabled", havingValue = "true")
public class CatalogDemoSeeder implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(CatalogDemoSeeder.class);

    private final BrandRepository brandRepository;
    private final CategoryRepository categoryRepository;
    private final UnitOfMeasureRepository uomRepository;
    private final ProductRepository productRepository;

    public CatalogDemoSeeder(BrandRepository brandRepository,
                             CategoryRepository categoryRepository,
                             UnitOfMeasureRepository uomRepository,
                             ProductRepository productRepository) {
        this.brandRepository = brandRepository;
        this.categoryRepository = categoryRepository;
        this.uomRepository = uomRepository;
        this.productRepository = productRepository;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        log.info("CatalogDemoSeeder: iniciando seed local de catálogo");
        Map<String, Long> brands = ensureBrands();
        Map<String, Long> categories = ensureCategories();
        Map<String, Long> uoms = ensureUoms();
        int created = 0;
        for (SkuSpec spec : CatalogSeedSkuCatalog.all()) {
            String sku = spec.sku().trim().toUpperCase();
            if (productRepository.existsBySku(sku)) {
                continue;
            }
            Long brandId = brands.get(spec.brandCode().toUpperCase());
            Long categoryId = categories.get(spec.categoryName());
            Long uomId = uoms.get(spec.uomAbbr().trim().toUpperCase());
            if (brandId == null || categoryId == null || uomId == null) {
                throw new IllegalStateException("Falta maestro para SKU " + sku
                        + " brand=" + brandId + " cat=" + categoryId + " uom=" + uomId);
            }
            Money listPrice = Money.pen(spec.price());
            Product product = Product.register(
                    sku,
                    spec.name(),
                    brandId,
                    categoryId,
                    uomId,
                    null,
                    listPrice,
                    spec.minStock(),
                    CostingMethod.STANDARD,
                    Money.zero(listPrice.currency())
            );
            productRepository.save(product);
            created++;
        }
        log.info("CatalogDemoSeeder: SKUs nuevos={}, total productos={}", created, productRepository.count());
    }

    private Map<String, Long> ensureBrands() {
        Map<String, Long> byCode = new HashMap<>();
        for (BrandDef def : CatalogSeedMasters.brands()) {
            Brand saved = brandRepository.findByName(def.name())
                    .orElseGet(() -> brandRepository.save(Brand.register(def.name(), def.code(), null, null)));
            byCode.put(saved.getCode(), saved.getId());
        }
        return byCode;
    }

    private Map<String, Long> ensureCategories() {
        Map<String, Long> byName = new HashMap<>();
        for (CategoryDef def : CatalogSeedMasters.categories()) {
            Long parentId = def.parentName() == null ? null : byName.get(def.parentName());
            Category saved = categoryRepository.findByName(def.name())
                    .orElseGet(() -> categoryRepository.save(
                            Category.create(def.name(), def.description(), parentId)));
            byName.put(saved.getName(), saved.getId());
        }
        return byName;
    }

    private Map<String, Long> ensureUoms() {
        Map<String, Long> byAbbr = new HashMap<>();
        for (UomDef def : CatalogSeedMasters.uoms()) {
            UnitOfMeasure saved = uomRepository.findByAbbreviation(def.abbreviation().trim().toUpperCase())
                    .or(() -> uomRepository.findByAbbreviation(def.abbreviation()))
                    .orElseGet(() -> uomRepository.save(
                            UnitOfMeasure.define(def.name(), def.abbreviation(), def.category())));
            byAbbr.put(saved.getAbbreviation(), saved.getId());
        }
        return byAbbr;
    }
}
