package com.valeerp.procurement;

import com.valeerp.kernel.DomainException;
import org.junit.jupiter.api.Test;
import org.springframework.core.env.StandardEnvironment;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class SupplierIdentityLookupTest {

    private final SupplierIdentityLookup lookup = new SupplierIdentityLookup(
            new IdentityLookupProperties(),
            new StandardEnvironment(),
            new UbigeoDirectory()
    );

    @Test
    void rucRequiresElevenDigits() {
        assertThrows(DomainException.class, () -> lookup.ruc("2010004721"));
    }

    @Test
    void dniRequiresEightDigits() {
        assertThrows(DomainException.class, () -> lookup.dni("1234567"));
    }

    @Test
    void dniWithoutKeyDoesNotCallTheProvider() {
        assertThrows(DomainException.class, () -> lookup.dni("12345678"));
    }

    @Test
    void fiscalAddressSplitsStreetAndDistrict() {
        FiscalAddressParser.Parsed parsed = FiscalAddressParser.parse("JR. CENTENARIO NRO 156 URB. LADERAS DE MELGAREJO");
        assertEquals(StreetType.JR, parsed.streetType());
        assertEquals("CENTENARIO", parsed.streetName());
        assertEquals("156", parsed.streetNumber());
        assertEquals("La Molina", new UbigeoDirectory().district("150114"));
    }
}
