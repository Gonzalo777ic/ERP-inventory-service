package com.valeerp.procurement;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Direcciones de las consultas públicas de RUC y DNI. La llave no tiene valor por defecto.
 */
@ConfigurationProperties(prefix = "valeerp.procurement.identity")
public class IdentityLookupProperties {

    private String openrucBaseUrl;
    private String apiintiBaseUrl;
    private String apiintiApiKey = "";

    public String getOpenrucBaseUrl() {
        return openrucBaseUrl;
    }

    public void setOpenrucBaseUrl(String openrucBaseUrl) {
        this.openrucBaseUrl = openrucBaseUrl;
    }

    public String getApiintiBaseUrl() {
        return apiintiBaseUrl;
    }

    public void setApiintiBaseUrl(String apiintiBaseUrl) {
        this.apiintiBaseUrl = apiintiBaseUrl;
    }

    public String getApiintiApiKey() {
        return apiintiApiKey;
    }

    public void setApiintiApiKey(String apiintiApiKey) {
        this.apiintiApiKey = apiintiApiKey;
    }
}
