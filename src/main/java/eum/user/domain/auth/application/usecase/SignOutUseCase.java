package eum.user.domain.auth.application.usecase;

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

    public void signOut(String userId) {
        String refreshToken = tokenRepository.getRefreshToken(userId);
        if (refreshToken == null) throw new BadRequestException("Already signed out");

        tokenRepository.deleteRefreshToken(userId);
        tokenRepository.blacklistToken(refreshToken, jwtProperties.getRefreshExpiration());
    }
}
