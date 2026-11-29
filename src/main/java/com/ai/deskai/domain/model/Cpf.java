package com.ai.deskai.domain.model;

import java.util.regex.Pattern;

public record Cpf(String value) {
    private static final Pattern PATTERN = Pattern.compile("^\\d{3}\\.?\\d{3}\\.?\\d{3}-?\\d{2}$");

    public Cpf {
        if (value == null || value.isEmpty()){
            throw new IllegalArgumentException("Cpf cannot be null or empty");
        }
        if (!PATTERN.matcher(value).matches()){
            throw new IllegalArgumentException("Cpf is not valid");
        }
        value = value.replaceAll("\\D","^\\d{11}$");
    }
}
