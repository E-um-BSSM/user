package eum.user.domain.auth.application.dto.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import eum.user.domain.auth.entity.User;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public record SignInResponse(
        String username,

        @JsonProperty("system_role")
        String systemRole,

        @JsonProperty("access_token")
        String accessToken,

        @JsonProperty("refresh_token")
        String refreshToken,

        @JsonProperty("expires_in")
        String expiresIn,

        Long currency,

        @JsonProperty("daily_compensation_at")
        String dailyCompensationAt,

        @JsonProperty("equipped_badge")
        String equippedBadge,

        @JsonProperty("auth_provider")
        String authProvider,

        String phone
) {
    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ISO_LOCAL_DATE_TIME;

    public static SignInResponse from(User user, String accessToken, String refreshToken, String expiresIn) {
        return new SignInResponse(
                user.getUsername(),
                user.getSystemRole().toString(),
                accessToken,
                refreshToken,
                expiresIn,
                user.getCurrency(),
                user.getDailyCompensationAt() != null ? user.getDailyCompensationAt().format(FORMATTER) : null,
                user.getEquippedBadge().toString(),
                user.getAuthProvider(),
                user.getPhone());
    }
}