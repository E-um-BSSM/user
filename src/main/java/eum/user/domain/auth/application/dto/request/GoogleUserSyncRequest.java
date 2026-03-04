package eum.user.domain.auth.application.dto.request;

import eum.user.domain.auth.entity.User;
import eum.user.global.constclass.SystemRole;

import java.util.UUID;

public record GoogleUserSyncRequest(
        String googleId,
        String email,
        String username) {
    public User toEntity() {
        return User.builder()
                .id(UUID.randomUUID().toString())
                .password(UUID.randomUUID().toString())
                .googleId(this.googleId())
                .email(this.email())
                .username(this.username)
                .authProvider("google")
                .systemRole(SystemRole.STUDENT)
                .build();
    }
}
