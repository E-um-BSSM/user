package eum.user.domain.profile.application.dto.request;

import com.fasterxml.jackson.annotation.JsonProperty;
import eum.user.domain.profile.entity.Profile;

public record ProfileRequest(
        @JsonProperty("img_url")
        String imgUrl
) {
    public Profile toEntity(String userId) {
        return Profile.builder()
                .userId(userId)
                .imgUrl(imgUrl)
                .build();
    }
}