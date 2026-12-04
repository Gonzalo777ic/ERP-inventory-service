package com.valeerp.procurement;

import java.text.Collator;
import java.util.Arrays;
import java.util.Currency;
import java.util.Comparator;
import java.util.Locale;
import java.util.stream.Stream;

/** Países ISO-3166 y monedas ISO-4217 que ya publica la plataforma Java. */
public final class WorldCatalog {

    private static final Locale SPANISH = Locale.forLanguageTag("es-PE");

    private WorldCatalog() {
    }

    public static Stream<Option> countries() {
        Collator collator = Collator.getInstance(SPANISH);
        return Arrays.stream(Locale.getISOCountries())
                .map(code -> new Option(code, new Locale("", code).getDisplayCountry(SPANISH)))
                .sorted(Comparator.comparing(Option::label, collator));
    }

    public static Stream<Option> currencies() {
        Collator collator = Collator.getInstance(SPANISH);
        return Currency.getAvailableCurrencies().stream()
                .map(currency -> new Option(currency.getCurrencyCode(), currency.getDisplayName(SPANISH)))
                .sorted(Comparator.comparing(Option::label, collator));
    }

    public static Stream<Option> documentKinds() {
        return Arrays.stream(SupplierDocumentKind.values()).map(kind -> new Option(kind.name(), kind.label()));
    }

    public static Stream<Option> standings() {
        return Arrays.stream(SupplierStanding.values()).map(item -> new Option(item.name(), item.label()));
    }

    public static Stream<Option> streetTypes() {
        return Arrays.stream(StreetType.values()).map(item -> new Option(item.name(), item.label()));
    }

    public static Stream<Option> purchaseOrderTypes() {
        return Arrays.stream(PurchaseOrderType.values()).map(item -> new Option(item.name(), item.label()));
    }

    public static Stream<Option> purchaseOrderSubtypes() {
        return Arrays.stream(PurchaseOrderSubtype.values()).map(item -> new Option(item.name(), item.label()));
    }

    public static Stream<Option> receptionMethods() {
        return Arrays.stream(PurchaseReceptionMethod.values()).map(item -> new Option(item.name(), item.label()));
    }

    public record Option(String code, String label) {
    }
}
