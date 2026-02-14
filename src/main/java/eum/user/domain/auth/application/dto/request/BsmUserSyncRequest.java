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
        User.builder()
            .bsmId(this.bsmId())
            .email(this.email())
            .username(this.username + "_" + UUID.randomUUID().toString().substring(0, 4))
            .password(passwordEncoder.encode("BSM_OAUTH_USER_" + UUID.randomUUID()))
            .authProvider("bsm")
            .role(SystemRole.STUDENT)
            .build();
    }
}