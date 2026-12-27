package com.ai.deskai.domain.model;

import java.util.Objects;
import java.util.regex.Pattern;

public record Email(String email) {
    private static final Pattern pattern = Pattern.compile("^(?!\\.)[\\w._%+-]+@(?!-)[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,}$");

    public Email {
        if (email == null || email.isEmpty()){
            throw new IllegalArgumentException("Email cannot be null or empty");
        }

        if (!pattern.matcher(email).matches()){
            throw new IllegalArgumentException("Email is not valid");
        }
        email = email.trim().toLowerCase();
    }
}
