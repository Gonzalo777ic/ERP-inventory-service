package com.valeerp.catalog.seed;

import com.valeerp.catalog.UomCategory;

import java.util.List;

/**
 * Maestros literales del seed de catálogo. Fixtures; no van en entidades ni controladores.
 */
final class CatalogSeedMasters {

    private CatalogSeedMasters() {
    }

    record BrandDef(String name, String code) {
    }

    record CategoryDef(String name, String description, String parentName) {
    }

    record UomDef(String name, String abbreviation, UomCategory category) {
    }

    static List<BrandDef> brands() {
        return List.of(
                new BrandDef("Intel Corporation", "INT"),
                new BrandDef("AMD", "AMD"),
                new BrandDef("Samsung Electronics", "SAM"),
                new BrandDef("LG Electronics", "LG"),
                new BrandDef("Logitech", "LOG"),
                new BrandDef("Generic Network", "GEN"),
                new BrandDef("Western Digital", "WD"),
                new BrandDef("Kingston", "KIN"),
                new BrandDef("Corsair", "COR"),
                new BrandDef("ASUS", "ASU"),
                new BrandDef("TP-Link", "TP"),
                new BrandDef("Ubiquiti", "UBQ"),
                new BrandDef("HP Inc.", "HP"),
                new BrandDef("APC by Schneider", "APC")
        );
    }

    static List<CategoryDef> categories() {
        return List.of(
                new CategoryDef("Electrónica", "Dispositivos electrónicos de consumo.", null),
                new CategoryDef("Computadoras", "Equipo de procesamiento.", null),
                new CategoryDef("Portátiles", "Laptops y ultrabooks.", "Electrónica"),
                new CategoryDef("Monitores", "Pantallas.", "Electrónica"),
                new CategoryDef("Periféricos", "Entrada/salida.", "Computadoras"),
                new CategoryDef("Almacenamiento", "SSD/HDD.", "Electrónica"),
                new CategoryDef("Componentes", "CPU/RAM/placas.", "Computadoras"),
                new CategoryDef("Redes", "Cableado y equipos de red.", "Electrónica"),
                new CategoryDef("Impresión", "Impresoras e insumos.", "Electrónica"),
                new CategoryDef("Energía", "UPS y poder.", "Electrónica"),
                new CategoryDef("Servicios", "Servicios técnicos.", null),
                new CategoryDef("Consumibles", "Insumos de taller.", null),
                new CategoryDef("Herramientas", "Herramientas de campo.", null)
        );
    }

    static List<UomDef> uoms() {
        return List.of(
                new UomDef("Unidad", "Un", UomCategory.UNIT),
                new UomDef("Caja", "CJA", UomCategory.UNIT),
                new UomDef("Kilogramo", "Kg", UomCategory.WEIGHT),
                new UomDef("Litro", "Lt", UomCategory.VOLUME),
                new UomDef("Paquete", "Pqt", UomCategory.UNIT),
                new UomDef("Metro", "M", UomCategory.LENGTH)
        );
    }
}
