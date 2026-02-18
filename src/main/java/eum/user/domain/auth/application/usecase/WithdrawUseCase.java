package eum.user.domain.auth.application.usecase;

import eum.user.domain.auth.application.dto.request.RefreshTokenRequest;
import eum.user.domain.auth.application.repository.TokenRepository;
import eum.user.domain.auth.application.repository.UserRepository;
import eum.user.domain.auth.entity.User;
import eum.user.global.config.JwtProperties;
import eum.user.global.exception.BadRequestException;
import eum.user.global.exception.UserNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class WithdrawUseCase {

    private final UserRepository userRepository;
    private final TokenRepository tokenRepository;
    private final JwtProperties jwtProperties;

    @Transactional
    public void withdraw(String userId, RefreshTokenRequest request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new UserNotFoundException("User not found"));

        if (!tokenRepository.existsRefreshToken(userId)) throw new BadRequestException("Invalid token");

        tokenRepository.deleteRefreshToken(userId);
        tokenRepository.blacklistToken(request.refreshToken(), jwtProperties.getRefreshExpiration());

        userRepository.delete(user);
    }
}
