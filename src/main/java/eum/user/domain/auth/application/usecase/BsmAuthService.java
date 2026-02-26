package eum.user.domain.auth.application.usecase;

import eum.user.domain.auth.application.dto.request.BsmUserSyncRequest;
import eum.user.domain.auth.application.dto.response.SignInResponse;
import eum.user.domain.auth.application.repository.TokenRepository;
import eum.user.domain.auth.application.repository.UserRepository;
import eum.user.domain.auth.entity.User;
import eum.user.domain.profile.application.usecase.CreateProfileUseCase;
import eum.user.global.config.JwtProperties;
import eum.user.global.exception.BadRequestException;
import eum.user.global.security.AccountLockService;
import eum.user.global.security.RateLimitService;
import eum.user.global.util.JwtUtil;
import leehj050211.bsmOauth.BsmOauth;
import leehj050211.bsmOauth.dto.resource.BsmUserResource;
import leehj050211.bsmOauth.exception.BsmOAuthCodeNotFoundException;
import leehj050211.bsmOauth.exception.BsmOAuthInvalidClientException;
import leehj050211.bsmOauth.exception.BsmOAuthTokenNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.IOException;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Date;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class BsmAuthService {

    private final BsmOauth bsmOauth;
    private final CreateProfileUseCase createProfileUseCase;
    private final UserRepository userRepository;
    private final TokenRepository tokenRepository;
    private final JwtUtil jwtUtil;
    private final BsmStateService bsmStateService;
    private final AccountLockService accountLockService;
    private final RateLimitService rateLimitService;
    private final JwtProperties jwtProperties;

    @Transactional
    public SignInResponse bsmLogin(String authCode, String state, String cookieState) {
        if (authCode == null || authCode.isBlank()) {
            throw new BadRequestException("BSM OAuth code is required");
        }

        bsmStateService.validateCookieState(state, cookieState);
        bsmStateService.validateAndConsume(state);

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
        Optional<User> user = userRepository.findByBsmId(request.bsmId());

        if (user.isPresent()) {
            user.get().setBsmId(request.bsmId());
        } else {
            User newUser = userRepository.save(request.toEntity());
            user = Optional.of(newUser);
        }

        createProfileUseCase.createProfile(user.get().getBsmId());

        String email = user.get().getEmail();

        accountLockService.resetFailedAttempts(email);
        rateLimitService.resetLoginAttempts(email);

        String accessToken = jwtUtil.generateAccessToken(user.get().getId(), email);
        String refreshToken = jwtUtil.generateRefreshToken(user.get().getId());

        tokenRepository.saveRefreshToken(user.get().getId(), refreshToken, jwtProperties.getRefreshExpiration());

        Date expirationDate = jwtUtil.getExpirationDateFromToken(accessToken);
        String expiresIn = LocalDateTime.ofInstant(expirationDate.toInstant(), ZoneId.systemDefault())
                .format(DateTimeFormatter.ISO_DATE_TIME);

        return SignInResponse.from(user.get(), accessToken, refreshToken, expiresIn);
    }
}
