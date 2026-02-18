package eum.user.domain.auth.application.usecase;

import eum.user.domain.auth.application.dto.request.RefreshTokenRequest;
import eum.user.domain.auth.application.repository.TokenRepository;
import eum.user.global.config.JwtProperties;
import eum.user.global.exception.BadRequestException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class SignOutUseCase {

    private final TokenRepository tokenRepository;
    private final JwtProperties jwtProperties;

    public void singOut(RefreshTokenRequest request, String userId) {
        if (!tokenRepository.existsRefreshToken(userId)) throw new BadRequestException("Invalid token");

        tokenRepository.deleteRefreshToken(userId);
        tokenRepository.blacklistToken(request.refreshToken(), jwtProperties.getRefreshExpiration());
    }
}
