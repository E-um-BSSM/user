package eum.user.domain.dto.response;

import eum.user.domain.entity.Profile;

import java.time.LocalDateTime;

public record ProfileResponse(
        String username,
        String imgUrl,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
    public static ProfileResponse from(String username, Profile profile) {
        return new ProfileResponse(
                username,
                profile.getImgUrl(),
                profile.getCreatedAt(),
                profile.getUpdatedAt()
        );
    }
}
