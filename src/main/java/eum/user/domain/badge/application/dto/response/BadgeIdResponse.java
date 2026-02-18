package eum.user.domain.badge.application.dto.response;

import eum.user.domain.badge.entity.UserBadge;

public record BadgeIdResponse(
        Long badgeId
) {
    public static BadgeIdResponse from(UserBadge badge) {
        return new BadgeIdResponse(badge.getId().getBadgeId());
    }
}
