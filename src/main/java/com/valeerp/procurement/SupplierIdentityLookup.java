package com.valeerp.procurement;

import com.fasterxml.jackson.annotation.JsonAutoDetect;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.valeerp.kernel.DomainException;
import org.springframework.core.env.Environment;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestClientResponseException;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.web.client.RestTemplate;

import java.time.Duration;

/**
 * Completa la ficha del proveedor con el padrón de RUC (OpenRUC) o de DNI (ApiInti).
 * La llave de ApiInti no sale de este servicio.
 */
@Service
public class SupplierIdentityLookup {

    static final int RUC_LENGTH = 11;
    static final int DNI_LENGTH = 8;
    private static final String REGISTRY_COUNTRY = "PE";
    private static final Duration CONNECT_TIMEOUT = Duration.ofSeconds(5);
    private static final Duration READ_TIMEOUT = Duration.ofSeconds(10);

    private final IdentityLookupProperties properties;
    private final Environment environment;
    private final UbigeoDirectory ubigeo;
    private final RestTemplate http;

    public SupplierIdentityLookup(IdentityLookupProperties properties, Environment environment, UbigeoDirectory ubigeo) {
        this.properties = properties;
        this.environment = environment;
        this.ubigeo = ubigeo;
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(CONNECT_TIMEOUT);
        factory.setReadTimeout(READ_TIMEOUT);
        this.http = new RestTemplate(factory);
    }

    public RucView ruc(String raw) {
        String number = digits(raw, RUC_LENGTH, "RUC");
        String base = requireBase(properties.getOpenrucBaseUrl(), "La consulta de RUC no está configurada");
        try {
            OpenRucBody body = http.getForObject(base + "/ruc/" + number, OpenRucBody.class);
            if (body == null || body.razonSocial == null || body.razonSocial.isBlank()) {
                throw new DomainException("No se encontró el RUC");
            }
            FiscalAddressParser.Parsed address = FiscalAddressParser.parse(body.direccion);
            return new RucView(
                    number,
                    body.razonSocial.trim(),
                    blankToNull(body.direccion),
                    blankToNull(body.estado),
                    blankToNull(body.condicion),
                    address.streetType() == null ? null : address.streetType().name(),
                    address.streetName(),
                    address.streetNumber(),
                    address.apartment(),
                    ubigeo.district(body.ubigeo),
                    blankToNull(body.ubigeo),
                    REGISTRY_COUNTRY
            );
        } catch (RestClientResponseException ex) {
            if (ex.getStatusCode().value() == 404) {
                throw new DomainException("No se encontró el RUC");
            }
            throw new DomainException("La consulta de RUC no está disponible");
        } catch (RestClientException ex) {
            throw new DomainException("La consulta de RUC no está disponible");
        }
    }

    public DniView dni(String raw) {
        String number = digits(raw, DNI_LENGTH, "DNI");
        String key = apiKey();
        if (key.isBlank()) {
            throw new DomainException("La consulta de DNI no está configurada");
        }
        String base = requireBase(properties.getApiintiBaseUrl(), "La consulta de DNI no está configurada");
        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(key);
        try {
            ApiIntiBody body = http.exchange(base + "/dni/" + number, HttpMethod.GET, new HttpEntity<>(headers), ApiIntiBody.class).getBody();
            if (body == null || !body.success || body.data == null) {
                throw new DomainException("No se encontró el DNI");
            }
            String name = displayName(body.data);
            if (name.isBlank()) {
                throw new DomainException("No se encontró el DNI");
            }
            return new DniView(
                    number,
                    name,
                    blankToNull(body.data.nombres),
                    blankToNull(body.data.apellidoPaterno),
                    blankToNull(body.data.apellidoMaterno),
                    REGISTRY_COUNTRY
            );
        } catch (RestClientResponseException ex) {
            if (ex.getStatusCode().value() == 404) {
                throw new DomainException("No se encontró el DNI");
            }
            if (ex.getStatusCode().value() == 401) {
                throw new DomainException("La consulta de DNI fue rechazada");
            }
            throw new DomainException("La consulta de DNI no está disponible");
        } catch (RestClientException ex) {
            throw new DomainException("La consulta de DNI no está disponible");
        }
    }

    private String apiKey() {
        if (properties.getApiintiApiKey() != null && !properties.getApiintiApiKey().isBlank()) {
            return properties.getApiintiApiKey().trim();
        }
        String fromEnv = environment.getProperty("APIINTI_API_KEY", "");
        return fromEnv == null ? "" : fromEnv.trim();
    }

    private static String requireBase(String base, String message) {
        if (base == null || base.isBlank()) {
            throw new DomainException(message);
        }
        String trimmed = base.trim();
        return trimmed.endsWith("/") ? trimmed.substring(0, trimmed.length() - 1) : trimmed;
    }

    private static String digits(String raw, int length, String label) {
        if (raw == null) {
            throw new DomainException("El " + label + " es obligatorio");
        }
        String number = raw.replaceAll("\\D", "");
        if (number.length() != length) {
            throw new DomainException("El " + label + " debe tener " + length + " dígitos");
        }
        return number;
    }

    private static String displayName(DniData data) {
        if (data.nombreCompleto != null && !data.nombreCompleto.isBlank()) {
            return data.nombreCompleto.trim();
        }
        return String.join(" ",
                text(data.apellidoPaterno),
                text(data.apellidoMaterno),
                text(data.nombres)
        ).replaceAll("\\s+", " ").trim();
    }

    private static String text(String value) {
        return value == null ? "" : value.trim();
    }

    private static String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }

    public record RucView(
            String number,
            String name,
            String address,
            String status,
            String condition,
            String streetType,
            String streetName,
            String streetNumber,
            String apartment,
            String district,
            String ubigeo,
            String countryCode
    ) {
    }

    public record DniView(
            String number,
            String name,
            String givenNames,
            String paternalSurname,
            String maternalSurname,
            String countryCode
    ) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    @JsonAutoDetect(fieldVisibility = JsonAutoDetect.Visibility.ANY)
    private static final class OpenRucBody {
        @JsonProperty("razon_social")
        private String razonSocial;
        private String estado;
        private String condicion;
        private String direccion;
        private String ubigeo;
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    @JsonAutoDetect(fieldVisibility = JsonAutoDetect.Visibility.ANY)
    private static final class ApiIntiBody {
        private boolean success;
        private DniData data;
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    @JsonAutoDetect(fieldVisibility = JsonAutoDetect.Visibility.ANY)
    private static final class DniData {
        private String nombres;
        private String apellidoPaterno;
        private String apellidoMaterno;
        private String nombreCompleto;
    }
}
