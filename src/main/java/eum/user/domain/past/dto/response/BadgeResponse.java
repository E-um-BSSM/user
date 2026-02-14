package eum.user.domain.past.dto.response;

import java.time.LocalDateTime;

public record BadgeResponse(
        String badgeName,
        String badgeDescription,
        LocalDateTime earnAt
) {
}
