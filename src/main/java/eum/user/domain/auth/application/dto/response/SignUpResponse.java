package eum.user.domain.auth.application.dto.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import eum.user.domain.auth.entity.User;

import java.time.format.DateTimeFormatter;

public record SignUpResponse(
        String username,

        String email,

        String phone,

        @JsonProperty("system_role")
        String systemRole,

        @JsonProperty("auth_provider")
        String authProvider,

        Long strength,

        @JsonProperty("created_at")
        String createdAt,

        Long currency,

        @JsonProperty("daily_compensation_at")
        String dailyCompensationAt,

        @JsonProperty("equipped_badge")
        String equippedBadge
) {
    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ISO_LOCAL_DATE_TIME;

    public static SignUpResponse from(User user) {
        return new SignUpResponse(
                user.getUsername(),
                user.getEmail(),
                user.getPhone(),
                user.getSystemRole().toString(),
                user.getAuthProvider(),
                user.getStrength(),
                user.getCreatedAt().format(FORMATTER),
                user.getCurrency(),
                user.getDailyCompensationAt() != null ? user.getDailyCompensationAt().format(FORMATTER) :  null,
                user.getEquippedBadge().toString()
        );
    }
}
