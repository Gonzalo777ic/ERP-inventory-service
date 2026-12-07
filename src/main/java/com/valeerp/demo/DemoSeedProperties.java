package com.valeerp.demo;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Parámetros del seed de demo local. Literales de entorno, no de dominio.
 * Prefijo: {@code valeerp.demo.seed}.
 */
@ConfigurationProperties(prefix = "valeerp.demo.seed")
public class DemoSeedProperties {

    /** Activa el seed operativo (proveedores, almacenes, stock, pickings, OP). */
    private boolean enabled = false;

    /** Empresa / legal entity usada en almacenes y libros de demo. */
    private long companyId = 1L;

    /** Actor registrado en cabeceras de picking / movimientos. */
    private String actor = "demo-seeder";

    public boolean isEnabled() {
        return enabled;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    public long getCompanyId() {
        return companyId;
    }

    public void setCompanyId(long companyId) {
        this.companyId = companyId;
    }

    public String getActor() {
        return actor == null || actor.isBlank() ? "demo-seeder" : actor.trim();
    }

    public void setActor(String actor) {
        this.actor = actor;
    }
}
