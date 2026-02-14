package eum.user.domain.past.dto.request;

public record SignInRequest(
        String email,
        String password
) {
}
