package eum.user.domain.profile.application.dto.request;

import eum.user.domain.profile.entity.Profile;

public record ProfileRequest(
        String imgUrl
) {
    public Profile toEntity(String userId) {
        return Profile.builder()
                .userId(userId)
                .imgUrl(imgUrl)
                .build();
    }
}