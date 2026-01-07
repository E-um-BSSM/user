package eum.user.domain.dto.reponse;

import java.time.LocalDateTime;

public record ProfileResponse(
        String username,
        String imgUrl,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
}
