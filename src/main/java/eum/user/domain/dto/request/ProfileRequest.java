package eum.user.domain.dto.request;

import eum.user.domain.entity.Profile;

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