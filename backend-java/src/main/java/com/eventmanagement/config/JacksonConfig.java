package com.eventmanagement.config;

import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.JsonDeserializer;
import com.fasterxml.jackson.databind.JsonSerializer;
import com.fasterxml.jackson.databind.SerializerProvider;
import org.springframework.boot.autoconfigure.jackson.Jackson2ObjectMapperBuilderCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.io.IOException;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;

/**
 * The React app sends dates as ISO strings ending in "Z" (e.g. 2026-12-19T12:30:00.000Z).
 * Jackson cannot read that into a LocalDateTime by default, which made every "create event"
 * request fail. Dates are stored as UTC and always sent back as UTC ISO strings.
 */
@Configuration
public class JacksonConfig {

    @Bean
    public Jackson2ObjectMapperBuilderCustomizer utcDateCustomizer() {
        return builder -> {
            builder.serializerByType(LocalDateTime.class, new JsonSerializer<LocalDateTime>() {
                @Override
                public void serialize(LocalDateTime value, JsonGenerator gen, SerializerProvider sp) throws IOException {
                    gen.writeString(value.toInstant(ZoneOffset.UTC).toString());
                }
            });
            builder.deserializerByType(LocalDateTime.class, new JsonDeserializer<LocalDateTime>() {
                @Override
                public LocalDateTime deserialize(JsonParser p, DeserializationContext ctxt) throws IOException {
                    String text = p.getText() == null ? "" : p.getText().trim();
                    if (text.isEmpty()) return null;
                    try {
                        Object parsed = DateTimeFormatter.ISO_DATE_TIME.parseBest(text, OffsetDateTime::from, LocalDateTime::from);
                        if (parsed instanceof OffsetDateTime odt) {
                            return odt.withOffsetSameInstant(ZoneOffset.UTC).toLocalDateTime();
                        }
                        return (LocalDateTime) parsed;
                    } catch (Exception e) {
                        throw new IllegalArgumentException("Invalid date: " + text);
                    }
                }
            });
        };
    }
}
