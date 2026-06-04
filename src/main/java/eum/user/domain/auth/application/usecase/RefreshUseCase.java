package eum.user.domain.auth.application.usecase;

import eum.user.domain.auth.application.dto.request.RefreshTokenRequest;
import eum.user.domain.auth.application.dto.response.AccessTokenResponse;
import eum.user.domain.auth.application.repository.TokenRepository;
import eum.user.domain.auth.application.repository.UserRepository;
import eum.user.domain.auth.entity.User;
import eum.user.global.exception.BadRequestException;
import eum.user.global.exception.UserNotFoundException;
import eum.user.global.util.JwtUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Date;

@Service
@RequiredArgsConstructor
public class RefreshUseCase {

    private final UserRepository userRepository;
    private final TokenRepository tokenRepository;
    private final JwtUtil jwtUtil;

    public AccessTokenResponse refreshAccessToken(RefreshTokenRequest request) {
        if (jwtUtil.validateToken(request.refreshToken()) && jwtUtil.isRefreshToken(request.refreshToken())
                && !tokenRepository.isBlacklisted(request.refreshToken())) {
            String userId = jwtUtil.getUserIdFromToken(request.refreshToken());
            User user = userRepository.findById(userId)
                    .orElseThrow(() -> new UserNotFoundException("User Not Found"));
            String newAccessToken = jwtUtil.generateAccessToken(userId, user.getEmail());
            Date newExpiresIn = jwtUtil.getExpirationDateFromToken(newAccessToken);
            String expiresIn = LocalDateTime.ofInstant(newExpiresIn.toInstant(), ZoneId.systemDefault())
                    .format(DateTimeFormatter.ISO_DATE_TIME);

            return AccessTokenResponse.from(newAccessToken, expiresIn);
        }

        throw new BadRequestException("Invalid Refresh Token");
    }
}
