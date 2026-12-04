package com.valeerp.procurement;

import java.util.List;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Parte el domicilio que devuelve el padrón de RUC en vía, nombre, número y departamento. */
public final class FiscalAddressParser {

    private static final List<Prefix> PREFIXES = List.of(
            new Prefix("PROLONGACION", StreetType.PROLONG),
            new Prefix("PROLONG.", StreetType.PROLONG),
            new Prefix("PROLON.", StreetType.PROLONG),
            new Prefix("AVENIDA", StreetType.AV),
            new Prefix("PASAJE", StreetType.PSJE),
            new Prefix("CALLE", StreetType.CAL),
            new Prefix("JIRON", StreetType.JR),
            new Prefix("PSJE.", StreetType.PSJE),
            new Prefix("PSJE", StreetType.PSJE),
            new Prefix("MZA.", StreetType.MZ),
            new Prefix("CAL.", StreetType.CAL),
            new Prefix("JR.", StreetType.JR),
            new Prefix("AV.", StreetType.AV),
            new Prefix("MZ.", StreetType.MZ)
    );

    private FiscalAddressParser() {
    }

    public static Parsed parse(String raw) {
        if (raw == null || raw.isBlank()) {
            return Parsed.empty();
        }
        String text = raw.trim().replaceAll("\\s+", " ");
        StreetType type = null;
        String rest = text;
        for (Prefix prefix : PREFIXES) {
            if (text.regionMatches(true, 0, prefix.text, 0, prefix.text.length())) {
                type = prefix.type;
                rest = text.substring(prefix.text.length()).replaceFirst("^[.\\s]+", "");
                break;
            }
        }
        String apartment = tokenAfter(rest, "DPTO");
        String number = tokenAfter(rest, "NRO");
        int cut = marker(rest);
        String name = cut >= 0 ? rest.substring(0, cut).trim() : rest;
        name = name.replaceAll("[,.]$", "").trim();
        return new Parsed(type, blank(name), blank(number), blank(apartment));
    }

    private static String tokenAfter(String text, String marker) {
        Matcher matcher = Pattern.compile("(?i)\\b" + marker + "\\.?\\s*([A-Z0-9-]+)").matcher(text);
        return matcher.find() ? matcher.group(1) : null;
    }

    private static int marker(String text) {
        String upper = text.toUpperCase(Locale.ROOT);
        int best = -1;
        for (String token : List.of(" NRO", " URB", " MZA", " MZ ", " LOTE", " DPTO", " INT")) {
            int index = upper.indexOf(token);
            if (index >= 0 && (best < 0 || index < best)) {
                best = index;
            }
        }
        return best;
    }

    private static String blank(String value) {
        return value == null || value.isBlank() ? null : value;
    }

    public record Parsed(StreetType streetType, String streetName, String streetNumber, String apartment) {
        static Parsed empty() {
            return new Parsed(null, null, null, null);
        }
    }

    private record Prefix(String text, StreetType type) {
    }
}
