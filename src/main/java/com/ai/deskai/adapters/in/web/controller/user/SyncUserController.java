package com.ai.deskai.adapters.in.web.controller.user;

import com.ai.deskai.domain.model.User;
import com.ai.deskai.features.auth.UserAuthenticated;
import com.ai.deskai.domain.model.Email;
import com.ai.deskai.features.usecase.user.SyncUserUseCase;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/me")
public class SyncUserController {

    private final SyncUserUseCase useCase;

    public SyncUserController(SyncUserUseCase useCase) {
        this.useCase = useCase;
    }

    @GetMapping
    @ResponseStatus(code = HttpStatus.OK)
    public User syncUser(@AuthenticationPrincipal Jwt jwt){
        UserAuthenticated authenticated = new UserAuthenticated(
                UUID.fromString(jwt.getSubject()),
                jwt.getClaimAsString("preferred_username"),
                new Email(jwt.getClaimAsString("email"))
        );

        return useCase.execute(authenticated);
    }
}
