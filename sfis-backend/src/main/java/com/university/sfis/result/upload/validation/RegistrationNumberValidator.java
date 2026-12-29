package com.university.sfis.result.upload.validation;

import java.util.regex.Pattern;
import org.springframework.stereotype.Component;

@Component
public class RegistrationNumberValidator {

    private static final Pattern VALID_REGISTRATION = Pattern.compile("[A-Za-z0-9][A-Za-z0-9/_-]{0,49}");

    public boolean isValid(String registrationNumber) {
        return registrationNumber != null
                && VALID_REGISTRATION.matcher(registrationNumber.trim()).matches();
    }
}
