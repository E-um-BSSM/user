package eum.user.domain.badge.application.dto.request;

import com.fasterxml.jackson.annotation.JsonProperty;
import eum.user.domain.badge.entity.BadgeUserId;
import eum.user.domain.badge.entity.UserBadge;
import jakarta.validation.constraints.NotNull;

public record BadgeRequest(
        @NotNull
        @JsonProperty("badge_id")
        Long badgeId,

        @NotNull
        @JsonProperty("user_id")
        String userId
) {
    public UserBadge toEntity() {
        return UserBadge.builder()
                .id(toIdEntity())
                .build();
    }

    public BadgeUserId toIdEntity() {
        return new BadgeUserId(userId, badgeId);
    }
}
