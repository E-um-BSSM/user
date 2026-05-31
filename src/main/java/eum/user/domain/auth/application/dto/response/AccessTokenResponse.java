package eum.user.domain.auth.application.dto.response;

import com.fasterxml.jackson.annotation.JsonProperty;

public record AccessTokenResponse(
        @JsonProperty("access_token")
        String accessToken,

        @JsonProperty("expires_in")
        String expiresIn
) {
    public static AccessTokenResponse from(String accessToken, String expiresIn) {
        return new AccessTokenResponse(accessToken, expiresIn);
    }
}
