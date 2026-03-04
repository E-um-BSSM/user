package eum.user.domain.badge.application.dto.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import eum.user.domain.badge.entity.UserBadge;

public record BadgeIdResponse(
        @JsonProperty("badge_id")
        Long badgeId
) {
    public static BadgeIdResponse from(UserBadge badge) {
        return new BadgeIdResponse(badge.getId().getBadgeId());
    }
}
