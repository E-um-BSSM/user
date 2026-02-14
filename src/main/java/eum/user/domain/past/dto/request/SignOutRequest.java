package eum.user.domain.past.dto.request;

import com.fasterxml.jackson.annotation.JsonProperty;

public record SignOutRequest(
                @JsonProperty("refresh_token") String refreshToken) {
}
