package eum.user.domain.past.dto.request;

import com.fasterxml.jackson.annotation.JsonProperty;

public record SignUpRequest(
                String username,
                String email,
                String password,
                String phone,
                @JsonProperty("auth_provider") String authProvider) {
}
