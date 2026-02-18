package eum.user.domain.auth.application.usecase;

import eum.user.domain.auth.application.dto.request.SignInRequest;
import eum.user.domain.auth.application.dto.response.SignInResponse;
import eum.user.domain.auth.application.repository.TokenRepository;
import eum.user.domain.auth.application.repository.UserRepository;
import eum.user.domain.auth.entity.User;
import eum.user.global.config.JwtProperties;
import eum.user.global.exception.BadRequestException;
import eum.user.global.exception.UserNotFoundException;
import eum.user.global.util.JwtUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Date;

@Service
@RequiredArgsConstructor
public class SignInUseCase {

    private final UserRepository userRepository;
    private final RateLimitService rateLimitService;
    private final AccountLockService accountLockService;
    private final JwtUtil jwtUtil;
    private final TokenRepository tokenRepository;
    private final JwtProperties jwtProperties;

    @Transactional(readOnly = true)
    public SignInResponse signIn(SignInRequest request) {
        String email = request.email();

        if (rateLimitService.isRateLimited(email)) {
            throw new BadRequestException("Too many login attempts. Please try again later.");
        }

        if (accountLockService.isAccountLocked(email)) {
            throw new BadRequestException("Account is locked due to too many failed attempts. Please try again later. Remaining attempts: " + accountLockService.getRemainingAttempts(email));
        }

        rateLimitService.incrementLoginAttempt(email);

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new UserNotFoundException("User Not Found"));

        if (!user.getPassword().equals(request.password())) {
            accountLockService.recordFailedAttempt(email);
            throw new BadRequestException("Invalid credentials. Remaining attempts: " + accountLockService.getRemainingAttempts(email));
        }

        /**
         * Generate signInResponse
         */
        accountLockService.resetFailedAttempts(email);
        rateLimitService.resetLoginAttempts(email);

        String accessToken = jwtUtil.generateAccessToken(user.getId(), email);
        String refreshToken = jwtUtil.generateRefreshToken(user.getId());

        tokenRepository.saveRefreshToken(user.getId(), refreshToken, jwtProperties.getRefreshExpiration());

        Date expirationDate = jwtUtil.getExpirationDateFromToken(accessToken);
        String expiresIn = LocalDateTime.ofInstant(expirationDate.toInstant(), ZoneId.systemDefault())
                .format(DateTimeFormatter.ISO_DATE_TIME);

        return SignInResponse.from(user, accessToken, refreshToken, expiresIn);
    }
}
