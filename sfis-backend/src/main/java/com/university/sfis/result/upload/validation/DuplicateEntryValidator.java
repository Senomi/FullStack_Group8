package com.university.sfis.result.upload.validation;

import java.util.HashSet;
import java.util.Locale;
import java.util.Set;
import org.springframework.stereotype.Component;

@Component
public class DuplicateEntryValidator {

    public Set<String> findDuplicates(Iterable<String> registrationNumbers) {
        Set<String> seen = new HashSet<>();
        Set<String> duplicates = new HashSet<>();
        for (String registrationNumber : registrationNumbers) {
            if (registrationNumber != null) {
                String normalized = registrationNumber.trim().toUpperCase(Locale.ROOT);
                if (!seen.add(normalized)) {
                    duplicates.add(normalized);
                }
            }
        }
        return duplicates;
    }
}
