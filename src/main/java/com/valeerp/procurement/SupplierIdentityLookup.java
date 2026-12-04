package com.valeerp.procurement;

import com.fasterxml.jackson.databind.JsonNode;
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
            JsonNode body = http.getForObject(base + "/ruc/" + number, JsonNode.class);
            return readRuc(number, body, ubigeo);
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
            JsonNode body = http.exchange(base + "/dni/" + number, HttpMethod.GET, new HttpEntity<>(headers), JsonNode.class).getBody();
            return readDni(number, body);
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

    static RucView readRuc(String number, JsonNode body, UbigeoDirectory districts) {
        if (body == null || body.path("razon_social").asText("").isBlank()) {
            throw new DomainException("No se encontró el RUC");
        }
        String direccion = text(body, "direccion");
        String ubigeo = text(body, "ubigeo");
        FiscalAddressParser.Parsed address = FiscalAddressParser.parse(direccion);
        return new RucView(
                number,
                body.path("razon_social").asText("").trim(),
                blankToNull(direccion),
                blankToNull(text(body, "estado")),
                blankToNull(text(body, "condicion")),
                address.streetType() == null ? null : address.streetType().name(),
                address.streetName(),
                address.streetNumber(),
                address.apartment(),
                districts.district(ubigeo),
                blankToNull(ubigeo),
                REGISTRY_COUNTRY
        );
    }

    static DniView readDni(String number, JsonNode body) {
        JsonNode data = body == null ? null : body.path("data");
        if (body == null || !body.path("success").asBoolean(false) || data == null || data.isMissingNode()) {
            throw new DomainException("No se encontró el DNI");
        }
        String name = text(data, "nombreCompleto");
        if (name.isBlank()) {
            name = String.join(" ", text(data, "apellidoPaterno"), text(data, "apellidoMaterno"), text(data, "nombres"))
                    .replaceAll("\\s+", " ")
                    .trim();
        }
        if (name.isBlank()) {
            throw new DomainException("No se encontró el DNI");
        }
        return new DniView(number, name, blankToNull(text(data, "nombres")), blankToNull(text(data, "apellidoPaterno")), blankToNull(text(data, "apellidoMaterno")), REGISTRY_COUNTRY);
    }

    private static String text(JsonNode node, String field) {
        String value = node.path(field).asText("");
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

}
