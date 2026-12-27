package com.ai.deskai.adapters.in.web.security;

import com.ai.deskai.domain.model.Email;
import com.ai.deskai.features.auth.UserAuthenticated;
import org.springframework.security.oauth2.jwt.Jwt;

import java.util.UUID;

public final class JwtUserExtractor {

    public static UserAuthenticated extract(Jwt jwt) {
        return new UserAuthenticated(
            UUID.fromString(jwt.getSubject()),
            jwt.getClaimAsString("preferred_username"),
            new Email(jwt.getClaimAsString("email")));
    }
}
