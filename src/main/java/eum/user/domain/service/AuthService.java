package eum.user.domain.service;

import eum.user.domain.dto.reponse.RefreshResponse;
import eum.user.domain.dto.reponse.SignInResponse;
import eum.user.domain.dto.reponse.SignOutResponse;
import eum.user.domain.dto.reponse.SignUpResponse;
import eum.user.domain.dto.request.RefreshRequest;
import eum.user.domain.dto.request.SignInRequest;
import eum.user.domain.dto.request.SignOutRequest;
import eum.user.domain.dto.request.SignUpRequest;
import eum.user.domain.entity.User;
import eum.user.domain.repository.TokenRepository;
import eum.user.domain.repository.UserRepository;
import eum.user.global.config.JwtProperties;
import eum.user.global.constclass.SystemRole;
import eum.user.global.exception.BadRequestException;
import eum.user.global.exception.NotFoundException;
import eum.user.global.util.JwtUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Date;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;
    private final TokenRepository tokenRepository;
    private final RateLimitService rateLimitService;
    private final AccountLockService accountLockService;
    private final JwtProperties jwtProperties;

    @Transactional
    public SignUpResponse signUp(SignUpRequest request) {
        userRepository.findByEmail(request.email())
                .ifPresent(u -> {throw new BadRequestException("Email already exists");});

        User user = User.builder()
                .username(request.username())
                .email(request.email())
                .password(passwordEncoder.encode(request.password()))
                .role(SystemRole.STUDENT)
                .build();
        User saved = userRepository.save(user);
        return SignUpResponse.from(saved);
    }

    @Transactional(readOnly = true)
    public SignInResponse signIn(SignInRequest request) {
        String email = request.email();

        // Rate Limiting 확인
        if (rateLimitService.isRateLimited(email)) {
            throw new BadRequestException("Too many login attempts. Please try again later.");
        }

        // 계정 잠금 확인
        if (accountLockService.isAccountLocked(email)) {
            int remainingAttempts = accountLockService.getRemainingAttempts(email);
            throw new BadRequestException("Account is locked due to too many failed attempts. Please try again later. Remaining attempts: " + remainingAttempts);
        }

        // Rate Limit 시도 횟수 증가
        rateLimitService.incrementLoginAttempt(email);

        // 사용자 조회
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> {
                    accountLockService.recordFailedAttempt(email);
                    return new NotFoundException("User not found");
                });

        // 비밀번호 검증
        if (!passwordEncoder.matches(request.password(), user.getPassword())) {
            accountLockService.recordFailedAttempt(email);
            int remainingAttempts = accountLockService.getRemainingAttempts(email);
            throw new BadRequestException("Invalid credentials. Remaining attempts: " + remainingAttempts);
        }

        // 로그인 성공 - 실패 카운터 및 Rate Limit 초기화
        accountLockService.resetFailedAttempts(email);
        rateLimitService.resetLoginAttempts(email);

        // JWT 토큰 생성
        String accessToken = jwtUtil.generateAccessToken(user.getUserId(), user.getEmail());
        String refreshToken = jwtUtil.generateRefreshToken(user.getUserId());

        // Refresh Token을 Redis에 저장
        tokenRepository.saveRefreshToken(user.getUserId(), refreshToken, jwtProperties.getRefreshExpiration());

        // 토큰 만료 시간 계산
        Date expirationDate = jwtUtil.getExpirationDateFromToken(accessToken);
        String expiresIn = LocalDateTime.ofInstant(expirationDate.toInstant(), ZoneId.systemDefault())
                .format(DateTimeFormatter.ISO_DATE_TIME);

        return new SignInResponse(
                user.getUsername(),
                user.getEquippedBadge(),
                user.getRole(),
                accessToken,
                refreshToken,
                expiresIn,
                user.getCurrency(),
                user.getDailyCompensationAt()
        );
    }

    public RefreshResponse refresh(RefreshRequest request) {
        String refreshToken = request.refreshToken();

        // Refresh Token 검증
        if (!jwtUtil.validateToken(refreshToken)) {
            throw new BadRequestException("Invalid refresh token");
        }

        // 블랙리스트 확인
        if (tokenRepository.isBlacklisted(refreshToken)) {
            throw new BadRequestException("Token has been revoked");
        }

        // Refresh Token인지 확인
        if (!jwtUtil.isRefreshToken(refreshToken)) {
            throw new BadRequestException("Token is not a refresh token");
        }

        // 사용자 ID 추출 및 사용자 조회
        String userId = jwtUtil.getUserIdFromToken(refreshToken);
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new NotFoundException("User not found"));

        // Redis에 저장된 Refresh Token과 비교
        String storedToken = tokenRepository.getRefreshToken(userId);
        if (storedToken == null || !storedToken.equals(refreshToken)) {
            throw new BadRequestException("Refresh token does not match or has been revoked");
        }

        // 새로운 Access Token 생성
        String newAccessToken = jwtUtil.generateAccessToken(user.getUserId(), user.getEmail());

        // 토큰 만료 시간 계산
        Date expirationDate = jwtUtil.getExpirationDateFromToken(newAccessToken);
        String expiresIn = LocalDateTime.ofInstant(expirationDate.toInstant(), ZoneId.systemDefault())
                .format(DateTimeFormatter.ISO_DATE_TIME);

        return new RefreshResponse(newAccessToken, expiresIn);
    }

    public SignOutResponse signOut(SignOutRequest request) {
        String refreshToken = request.refreshToken();

        // Refresh Token 검증 (만료된 토큰도 처리하기 위해 검증만 수행)
        if (jwtUtil.validateToken(refreshToken)) {
            String userId = jwtUtil.getUserIdFromToken(refreshToken);

            // Redis에서 Refresh Token 삭제
            tokenRepository.deleteRefreshToken(userId);

            // Refresh Token을 블랙리스트에 추가
            tokenRepository.blacklistToken(refreshToken, jwtProperties.getRefreshExpiration());
        }

        return new SignOutResponse("Signed out successfully");
    }
}
