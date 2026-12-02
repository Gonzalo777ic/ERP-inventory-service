package com.valeerp.kernel;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.core.JsonToken;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.JsonDeserializer;
import com.fasterxml.jackson.databind.JsonNode;

import java.io.IOException;
import java.math.BigDecimal;

/**
 * Acepta un monto suelto o el objeto {@code {amount, currency}}.
 * Un número sin moneda usa la moneda por defecto del contexto.
 */
public final class MoneyDeserializer extends JsonDeserializer<Money> {

    @Override
    public Money deserialize(JsonParser parser, DeserializationContext context) throws IOException {
        JsonToken token = parser.currentToken();
        if (token == JsonToken.VALUE_NULL) {
            return null;
        }
        if (token == JsonToken.VALUE_NUMBER_INT || token == JsonToken.VALUE_NUMBER_FLOAT) {
            return Money.fromJson(parser.getDecimalValue(), null);
        }
        if (token == JsonToken.VALUE_STRING) {
            String text = parser.getText();
            if (text == null || text.isBlank()) {
                return null;
            }
            return Money.fromJson(new BigDecimal(text.trim()), null);
        }

        JsonNode node = parser.readValueAsTree();
        JsonNode amountNode = node.get("amount");
        BigDecimal amount = amountNode == null || amountNode.isNull() ? null : amountNode.decimalValue();
        String currency = text(node, "currency");
        if (currency == null) {
            currency = text(node, "currencyCode");
        }
        return Money.fromJson(amount, currency);
    }

    private static String text(JsonNode node, String field) {
        JsonNode value = node.get(field);
        if (value == null || value.isNull()) {
            return null;
        }
        String text = value.asText();
        return text == null || text.isBlank() ? null : text;
    }
}
