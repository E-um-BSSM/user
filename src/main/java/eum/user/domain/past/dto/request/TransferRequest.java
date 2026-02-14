package eum.user.domain.past.dto.request;

public record TransferRequest(
        String receiverId,
        Long amount
) {
}
