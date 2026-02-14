package eum.user.domain.past.dto.request;

public record BsmUserSyncRequest(
        String bsmId,
        String email,
        String username
) {
}
