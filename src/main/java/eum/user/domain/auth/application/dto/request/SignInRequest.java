package eum.user.domain.auth.application.dto.request;

import jakarta.validation.constraints.NotNull;

public record SignInRequest(
        @NotNull
        String email,

        @NotNull
        String password
) {
}