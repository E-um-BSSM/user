package eum.user.domain.past.dto.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import eum.user.domain.profile.entity.User;

import java.time.LocalDateTime;

public record SignUpResponse(
        String username,
        String email,
        String phone,
        @JsonProperty("system_role") String systemRole,
        @JsonProperty("auth_provider") String authProvider,
        Long strength,
        @JsonProperty("created_at") LocalDateTime createdAt,
        Long currency,
        @JsonProperty("daily_compensation_at") LocalDateTime dailyCompensationAt,
        @JsonProperty("equipped_badge") String equippedBadge) {
    public static SignUpResponse from(User user) {
        return new SignUpResponse(
                user.getUsername(),
                user.getEmail(),
                user.getPhone(),
                user.getRole() != null ? user.getRole().name().toLowerCase() : null,
                user.getAuthProvider(),
                user.getStrength(),
                user.getCreatedAt(),
                user.getCurrency(),
                user.getDailyCompensationAt(),
                user.getEquippedBadge());
    }
}
