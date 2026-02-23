package eum.user.domain.auth.application.dto.request;

import eum.user.domain.auth.entity.User;
import eum.user.global.constclass.SystemRole;

import java.util.UUID;

public record BsmUserSyncRequest(
        String bsmId,
        String email,
        String username
) {
    public User toEntity() {
        return User.builder()
            .id(UUID.randomUUID().toString())
            .password(UUID.randomUUID().toString())
            .bsmId(this.bsmId())
            .email(this.email())
            .username(this.username)
            .authProvider("bsm")
            .systemRole(SystemRole.STUDENT)
            .build();
    }
}