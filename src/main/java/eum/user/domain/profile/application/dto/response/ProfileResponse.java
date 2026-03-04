package eum.user.domain.profile.application.dto.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import eum.user.domain.profile.entity.Profile;

import java.time.LocalDateTime;

public record ProfileResponse(
        String username,

        @JsonProperty("img_url")
        String imgUrl,

        @JsonProperty("created_at")
        LocalDateTime createdAt,

        @JsonProperty("updated_at")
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
