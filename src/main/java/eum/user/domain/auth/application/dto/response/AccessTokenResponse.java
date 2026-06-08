package eum.user.domain.auth.application.dto.response;

import com.fasterxml.jackson.annotation.JsonProperty;

public record AccessTokenResponse(
        @JsonProperty("access_token")
        String accessToken,

        @JsonProperty("expires_in")
        long expiresIn
) {
    public static AccessTokenResponse from(String accessToken, long expiresIn) {
        return new AccessTokenResponse(accessToken, expiresIn);
    }
}
