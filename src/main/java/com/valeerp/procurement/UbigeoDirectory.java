package com.valeerp.procurement;

import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

/**
 * Distrito según el ubigeo INEI. Fuente: geodir/ubigeo-peru {@code geodir-ubigeo-inei.csv}.
 */
@Component
public class UbigeoDirectory {

    private final Map<String, String> districtByCode;

    public UbigeoDirectory() {
        try {
            this.districtByCode = load(new ClassPathResource("ubigeo-inei.csv"));
        } catch (IOException ex) {
            throw new UncheckedIOException(ex);
        }
    }

    public String district(String ubigeo) {
        if (ubigeo == null) {
            return null;
        }
        String code = ubigeo.replaceAll("\\D", "");
        return districtByCode.get(code);
    }

    static Map<String, String> load(ClassPathResource resource) throws IOException {
        Map<String, String> districts = new HashMap<>();
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(resource.getInputStream(), StandardCharsets.UTF_8))) {
            String line = reader.readLine();
            while ((line = reader.readLine()) != null) {
                if (line.isBlank()) {
                    continue;
                }
                String[] parts = line.split(",", 3);
                if (parts.length < 2) {
                    continue;
                }
                String code = parts[0].replace("\uFEFF", "").trim();
                if (code.length() == 6 && code.chars().allMatch(Character::isDigit)) {
                    districts.put(code, title(parts[1].trim()));
                }
            }
        }
        return districts;
    }

    private static String title(String raw) {
        String lower = raw.toLowerCase(Locale.ROOT);
        StringBuilder out = new StringBuilder(lower.length());
        boolean cap = true;
        for (int i = 0; i < lower.length(); i++) {
            char current = lower.charAt(i);
            if (cap && Character.isLetter(current)) {
                out.append(Character.toTitleCase(current));
                cap = false;
            } else {
                out.append(current);
                cap = current == ' ' || current == '-';
            }
        }
        return out.toString();
    }
}
