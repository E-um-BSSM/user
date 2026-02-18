package eum.user.domain.badge.application.dto.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import eum.user.domain.badge.entity.UserBadge;

import java.util.List;

public record BadgeFullListResponse(
        @JsonProperty("badge_count")
        Long badgeCount,
        List<BadgeFullResponse> badges
) {
    public static BadgeFullListResponse from(List<BadgeFullResponse> badges) {
        return new BadgeFullListResponse(
                badges.stream().count(),
                badges
        );
    }
}
