package com.tarifaagua.web.json;

import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.databind.SerializerProvider;
import com.fasterxml.jackson.databind.ser.std.StdSerializer;

import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;

public class BigDecimalScale2Serializer extends StdSerializer<BigDecimal> {

    public BigDecimalScale2Serializer() {
        super(BigDecimal.class);
    }

    @Override
    public void serialize(BigDecimal value, JsonGenerator gen, SerializerProvider provider) throws IOException {
        BigDecimal scaled = value.setScale(2, RoundingMode.HALF_UP);
        // Mantem o valor como numero no JSON, sem converter para string.
        gen.writeRawValue(scaled.toPlainString());
    }
}
