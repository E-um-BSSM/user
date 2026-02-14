package eum.user.domain.past.service;

import eum.user.domain.profile.entity.User;
import eum.user.domain.past.dto.request.*;
import eum.user.domain.past.dto.response.*;
import eum.user.domain.past.repository.TokenRepository;
import eum.user.domain.profile.application.repository.UserRepository;
import eum.user.global.config.JwtProperties;
import eum.user.global.constclass.SystemRole;
import eum.user.global.exception.BadRequestException;
import eum.user.global.exception.NotFoundException;
import eum.user.global.util.JwtUtil;
import io.jsonwebtoken.Claims;
import leehj050211.bsmOauth.BsmOauth;
import leehj050211.bsmOauth.dto.resource.BsmUserResource;
import leehj050211.bsmOauth.exception.BsmOAuthCodeNotFoundException;
import leehj050211.bsmOauth.exception.BsmOAuthInvalidClientException;
import leehj050211.bsmOauth.exception.BsmOAuthTokenNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.IOException;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Date;
import java.util.UUID;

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
    private final BsmOauth bsmOauth;

    @Transactional
    public SignUpResponse signUp(SignUpRequest request) {
        userRepository.findByEmail(request.email())
                .ifPresent(u -> {
                    throw new BadRequestException("Email already exists");
                });

        User user = User.builder()
                .username(request.username())
                .email(request.email())
                .password(passwordEncoder.encode(request.password()))
                .phone(request.phone())
                .authProvider(request.authProvider())
                .role(SystemRole.STUDENT)
                .build();
        User saved = userRepository.save(user);
        return SignUpResponse.from(saved);
    }

    @Transactional
    public SignInResponse bsmLogin(String authCode) {
        try {
            String token = bsmOauth.getToken(authCode);
            BsmUserResource resource = bsmOauth.getResource(token);

            String bsmId = String.valueOf(resource.getUserCode());
            String email = resource.getEmail();
            String nickname = resource.getNickname();

            return syncBsmUser(new BsmUserSyncRequest(bsmId, email, nickname));

        } catch (BsmOAuthCodeNotFoundException e) {
            throw new BadRequestException("BSM OAuth code not found");
        } catch (BsmOAuthTokenNotFoundException e) {
            throw new BadRequestException("BSM OAuth token not found");
        } catch (BsmOAuthInvalidClientException e) {
            throw new BadRequestException("BSM OAuth invalid client configuration");
        } catch (IOException e) {
            throw new RuntimeException("BSM OAuth IO error", e);
        }
    }

    @Transactional
    public SignInResponse syncBsmUser(BsmUserSyncRequest request) {
        User user = userRepository.findByBsmId(request.bsmId())
                .orElseGet(() -> {
                    String uniqueUsername = request.username();
                    if (userRepository.findByUsername(uniqueUsername).isPresent()) {
                        uniqueUsername = uniqueUsername + "_" + UUID.randomUUID().toString().substring(0, 4);
                    }

                    return User.builder()
                            .bsmId(request.bsmId())
                            .email(request.email())
                            .username(uniqueUsername)
                            .password(passwordEncoder.encode("BSM_OAUTH_USER_" + UUID.randomUUID()))
                            .authProvider("bsm")
                            .role(SystemRole.STUDENT)
                            .build();
                });

        User saved = userRepository.save(user);
        return generateSignInResponse(saved);
    }

    @Transactional(readOnly = true)
    public SignInResponse signIn(SignInRequest request) {
        String email = request.email();

        if (rateLimitService.isRateLimited(email)) {
            throw new BadRequestException("Too many login attempts. Please try again later.");
        }

        if (accountLockService.isAccountLocked(email)) {
            int remainingAttempts = accountLockService.getRemainingAttempts(email);
            throw new BadRequestException(
                    "Account is locked due to too many failed attempts. Please try again later. Remaining attempts: "
                            + remainingAttempts);
        }

        rateLimitService.incrementLoginAttempt(email);

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> {
                    accountLockService.recordFailedAttempt(email);
                    return new NotFoundException("User not found");
                });

        if (!passwordEncoder.matches(request.password(), user.getPassword())) {
            accountLockService.recordFailedAttempt(email);
            int remainingAttempts = accountLockService.getRemainingAttempts(email);
            throw new BadRequestException("Invalid credentials. Remaining attempts: " + remainingAttempts);
        }

        accountLockService.resetFailedAttempts(email);
        rateLimitService.resetLoginAttempts(email);

        return generateSignInResponse(user);
    }

    private SignInResponse generateSignInResponse(User user) {
        String accessToken = jwtUtil.generateAccessToken(user.getUserId(), user.getEmail());
        String refreshToken = jwtUtil.generateRefreshToken(user.getUserId());

        tokenRepository.saveRefreshToken(user.getUserId(), refreshToken, jwtProperties.getRefreshExpiration());

        Date expirationDate = jwtUtil.getExpirationDateFromToken(accessToken);
        String expiresIn = LocalDateTime.ofInstant(expirationDate.toInstant(), ZoneId.systemDefault())
                .format(DateTimeFormatter.ISO_DATE_TIME);

        return SignInResponse.from(user, accessToken, refreshToken, expiresIn);
    }

    public RefreshResponse refresh(RefreshRequest request) {
        String refreshToken = request.refreshToken();

        Claims claims;
        try {
            claims = jwtUtil.parseClaims(refreshToken);
        } catch (Exception e) {
            throw new BadRequestException("Invalid or expired refresh token");
        }

        if (!"refresh".equals(claims.get("type", String.class))) {
            throw new BadRequestException("Token is not a refresh token");
        }

        if (tokenRepository.isBlacklisted(refreshToken)) {
            throw new BadRequestException("Token has been revoked");
        }

        String userId = claims.getSubject();
        String storedToken = tokenRepository.getRefreshToken(userId);

        if (storedToken == null || !storedToken.equals(refreshToken)) {
            throw new BadRequestException("Refresh token is invalid or has been replaced");
        }

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new NotFoundException("User not found"));

        String newAccessToken = jwtUtil.generateAccessToken(user.getUserId(), user.getEmail());
        Date expirationDate = jwtUtil.getExpirationDateFromToken(newAccessToken);
        String expiresIn = java.time.format.DateTimeFormatter.ISO_INSTANT.format(expirationDate.toInstant());

        return new RefreshResponse(newAccessToken, expiresIn);
    }

    public SignOutResponse signOut(SignOutRequest request) {
        String refreshToken = request.refreshToken();

        try {
            Claims claims = jwtUtil.parseClaims(refreshToken);
            String userId = claims.getSubject();
            tokenRepository.deleteRefreshToken(userId);
            tokenRepository.blacklistToken(refreshToken, jwtProperties.getRefreshExpiration());
        } catch (Exception e) {
            // Ignore if token is already invalid/expired
        }

        return new SignOutResponse("Signed out successfully");
    }

    @Transactional
    public WithdrawResponse withdraw(String userId, SignOutRequest request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new NotFoundException("User not found"));

        signOut(request);
        userRepository.delete(user);

        return new WithdrawResponse("User withdrawn successfully");
    }
}
