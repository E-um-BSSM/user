package eum.user.domain.past.dto.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import eum.user.domain.profile.entity.User;

import java.time.LocalDateTime;

public record SignInResponse(
        String username,
        @JsonProperty("system_role") String systemRole,
        @JsonProperty("access_token") String accessToken,
        @JsonProperty("refresh_token") String refreshToken,
        @JsonProperty("expires_in") String expiresIn,
        Long currency,
        @JsonProperty("daily_compensation_at") LocalDateTime dailyCompensationAt,
        @JsonProperty("equipped_badge") String equippedBadge,
        @JsonProperty("auth_provider") String authProvider,
        String phone) {
    public static SignInResponse from(User user, String accessToken, String refreshToken, String expiresIn) {
        return new SignInResponse(
                user.getUsername(),
                user.getRole() != null ? user.getRole().name().toLowerCase() : null,
                accessToken,
                refreshToken,
                expiresIn,
                user.getCurrency(),
                user.getDailyCompensationAt(),
                user.getEquippedBadge(),
                user.getAuthProvider(),
                user.getPhone());
    }
}
