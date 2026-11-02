package ru.itmo.bookcreature.domain;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;
import java.time.ZonedDateTime;

/** ISO string preserves the original zone as well as the instant. */
@Converter(autoApply = true)
public class ZonedDateTimeConverter implements AttributeConverter<ZonedDateTime, String> {
    public String convertToDatabaseColumn(ZonedDateTime value) {
        return value == null ? null : value.toString();
    }

    public ZonedDateTime convertToEntityAttribute(String value) {
        return value == null ? null : ZonedDateTime.parse(value);
    }
}
