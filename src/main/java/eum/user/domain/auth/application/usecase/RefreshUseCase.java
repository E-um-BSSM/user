package eum.user.domain.auth.application.usecase;

import eum.user.domain.auth.application.dto.response.AccessTokenResponse;
import eum.user.domain.auth.application.repository.TokenRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class RefreshUseCase {

    private final TokenRepository tokenRepository;

    public AccessTokenResponse refreshAccessToken(String refreshToken, String userId) {

    }
}
