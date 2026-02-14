package eum.user.domain.past.dto.response;

import java.time.LocalDateTime;

public record ItemSearchResponse(
        Long itemId,
        Boolean isEquipped,
        LocalDateTime obtainedAt
) {
}
