package eum.user.domain.past.dto.response;

import com.fasterxml.jackson.annotation.JsonProperty;

public record RefreshResponse(
                @JsonProperty("access_token") String accessToken,
                @JsonProperty("expires_in") String expiresIn) {
}
