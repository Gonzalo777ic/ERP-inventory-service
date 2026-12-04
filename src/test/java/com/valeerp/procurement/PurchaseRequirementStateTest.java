package com.valeerp.procurement;

import com.valeerp.kernel.DomainException;
import org.junit.jupiter.api.Test;

import java.time.Instant;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class PurchaseRequirementStateTest {

    @Test
    void draftOpensAndCancelsWithoutDeleting() {
        PurchaseRequirement requirement = PurchaseRequirement.draft(
                1L,
                2L,
                "operaciones@example.com",
                "Materiales para extrusión",
                Instant.parse("2026-12-04T15:00:00Z")
        );
        assertEquals(PurchaseRequirementStatus.DRAFT, requirement.getStatus());
        requirement.open(Instant.parse("2026-12-04T15:05:00Z"));
        assertEquals(PurchaseRequirementStatus.OPEN, requirement.getStatus());
        requirement.cancel("Ya no aplica", Instant.parse("2026-12-04T16:00:00Z"));
        assertEquals(PurchaseRequirementStatus.CANCELLED, requirement.getStatus());
        assertThrows(DomainException.class, requirement::ensureLinkable);
    }

    @Test
    void linkDetachesAndRelinks() {
        PurchaseRequirementOrderLink link = PurchaseRequirementOrderLink.link(
                10L,
                20L,
                "operaciones@example.com",
                Instant.parse("2026-12-04T15:00:00Z")
        );
        assertEquals(RequirementOrderLinkStatus.LINKED, link.getStatus());
        link.detach("operaciones@example.com", Instant.parse("2026-12-04T16:00:00Z"));
        assertEquals(RequirementOrderLinkStatus.DETACHED, link.getStatus());
        link.relink("operaciones@example.com", Instant.parse("2026-12-04T17:00:00Z"));
        assertEquals(RequirementOrderLinkStatus.LINKED, link.getStatus());
    }
}
