package eum.user.domain.dto.request;

public record BsmUserSyncRequest(
        String bsmId,
        String email,
        String username
) {
}
