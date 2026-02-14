package eum.user.domain.auth.application.dto.request;

import com.fasterxml.jackson.annotation.JsonProperty;
import eum.user.domain.auth.entity.User;
import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public record SignUpRequest(
        @NotNull
        String username,

        @NotNull
        String email,

        @NotNull
        String password,

        String phone,

        @JsonProperty("auth_provider")
        String authProvider
) {
    public User toEntity() {
        return User.builder()
                .id(UUID.randomUUID().toString()) // 나중에 바꾸기
                .username(username)
                .email(email)
                .password(password)
                .build();
    }
}
