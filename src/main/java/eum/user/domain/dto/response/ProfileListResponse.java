package eum.user.domain.dto.response;

import java.util.List;

public record ProfileListResponse(
        List<ProfileResponse> profiles
) {
    public static ProfileListResponse of(List<ProfileResponse> responses) {
        return new ProfileListResponse(responses);
    }
}
