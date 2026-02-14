package eum.user.domain.past.dto.request;

import com.fasterxml.jackson.annotation.JsonProperty;

public record RefreshRequest(
        @JsonProperty("refresh_token") String refreshToken) {
}