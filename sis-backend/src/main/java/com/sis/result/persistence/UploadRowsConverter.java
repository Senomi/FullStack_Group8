package com.sis.result.persistence;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.sis.result.upload.entity.ResultUploadRow;
import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

import java.util.ArrayList;
import java.util.List;

@Converter
public class UploadRowsConverter implements AttributeConverter<List<ResultUploadRow>, String> {
    private static final ObjectMapper MAPPER = new ObjectMapper();

    @Override
    public String convertToDatabaseColumn(List<ResultUploadRow> rows) {
        try {
            return MAPPER.writeValueAsString(rows == null ? List.of() : rows);
        } catch (JsonProcessingException ex) {
            throw new IllegalStateException("Could not serialize upload rows", ex);
        }
    }

    @Override
    public List<ResultUploadRow> convertToEntityAttribute(String value) {
        if (value == null || value.isBlank()) return new ArrayList<>();
        try {
            return MAPPER.readValue(value, new TypeReference<List<ResultUploadRow>>() {});
        } catch (JsonProcessingException ex) {
            throw new IllegalStateException("Could not deserialize upload rows", ex);
        }
    }
}
