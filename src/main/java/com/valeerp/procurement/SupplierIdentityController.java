package com.valeerp.procurement;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Consulta de RUC y DNI para completar un proveedor. No guarda la ficha.
 */
@RestController
@RequestMapping("/api/v1/suppliers")
public class SupplierIdentityController {

    private final SupplierIdentityLookup lookup;

    public SupplierIdentityController(SupplierIdentityLookup lookup) {
        this.lookup = lookup;
    }

    @GetMapping("/ruc/{numero}")
    public SupplierIdentityLookup.RucView ruc(@PathVariable String numero) {
        return lookup.ruc(numero);
    }

    @GetMapping("/dni/{numero}")
    public SupplierIdentityLookup.DniView dni(@PathVariable String numero) {
        return lookup.dni(numero);
    }
}
