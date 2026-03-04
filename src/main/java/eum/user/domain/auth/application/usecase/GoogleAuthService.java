package eum.user.domain.auth.application.usecase;

import com.fasterxml.jackson.annotation.JsonProperty;
import eum.user.domain.auth.application.dto.request.GoogleUserSyncRequest;
import eum.user.domain.auth.application.dto.response.SignInResponse;
import eum.user.domain.auth.application.repository.TokenRepository;
import eum.user.domain.auth.application.repository.UserRepository;
import eum.user.domain.auth.entity.User;
import eum.user.domain.profile.application.usecase.CreateProfileUseCase;
import eum.user.global.config.GoogleOauthConfig;
import eum.user.global.config.JwtProperties;
import eum.user.global.exception.BadRequestException;
import eum.user.global.security.AccountLockService;
import eum.user.global.security.RateLimitService;
import eum.user.global.util.JwtUtil;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Date;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class GoogleAuthService {

    private final GoogleOauthConfig googleOauthConfig;
    private final CreateProfileUseCase createProfileUseCase;
    private final UserRepository userRepository;
    private final TokenRepository tokenRepository;
    private final JwtUtil jwtUtil;
    private final GoogleStateService googleStateService;
    private final AccountLockService accountLockService;
    private final RateLimitService rateLimitService;
    private final JwtProperties jwtProperties;
    private final RestTemplate restTemplate = new RestTemplate();

    @Transactional
    public SignInResponse googleLogin(String authCode, String state, String cookieState) {
        if (authCode == null || authCode.isBlank()) {
            throw new BadRequestException("Google OAuth code is required");
        }

        googleStateService.validateCookieState(state, cookieState);
        googleStateService.validateAndConsume(state);

        try {
            // 1. Get Access Token
            String tokenUrl = "https://oauth2.googleapis.com/token";
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);

            MultiValueMap<String, String> params = new LinkedMultiValueMap<>();
            params.add("code", authCode);
            params.add("client_id", googleOauthConfig.getClientId());
            params.add("client_secret", googleOauthConfig.getClientSecret());
            params.add("redirect_uri", googleOauthConfig.getRedirectUri());
            params.add("grant_type", "authorization_code");

            HttpEntity<MultiValueMap<String, String>> request = new HttpEntity<>(params, headers);
            ResponseEntity<GoogleTokenResponse> tokenResponseEntity = restTemplate.postForEntity(tokenUrl, request,
                    GoogleTokenResponse.class);
            String accessToken = tokenResponseEntity.getBody().getAccessToken();

            // 2. Get User Info
            String userInfoUrl = "https://www.googleapis.com/oauth2/v2/userinfo";
            HttpHeaders userInfoHeaders = new HttpHeaders();
            userInfoHeaders.setBearerAuth(accessToken);

            HttpEntity<Void> userInfoRequest = new HttpEntity<>(userInfoHeaders);
            ResponseEntity<GoogleUserInfo> userInfoResponseEntity = restTemplate.exchange(userInfoUrl, HttpMethod.GET,
                    userInfoRequest, GoogleUserInfo.class);
            GoogleUserInfo userInfo = userInfoResponseEntity.getBody();

            String googleId = userInfo.getId();
            String email = userInfo.getEmail();
            String name = userInfo.getName();

            return syncGoogleUser(new GoogleUserSyncRequest(googleId, email, name != null ? name : "GoogleUser"));

        } catch (HttpClientErrorException e) {
            throw new BadRequestException("Google OAuth failed: " + e.getMessage());
        } catch (Exception e) {
            throw new RuntimeException("Google OAuth error", e);
        }
    }

    @Transactional
    public SignInResponse syncGoogleUser(GoogleUserSyncRequest request) {
        Optional<User> user = userRepository.findByGoogleId(request.googleId());

        if (user.isPresent()) {
            user.get().setGoogleId(request.googleId());
        } else {
            User newUser = userRepository.save(request.toEntity());
            user = Optional.of(newUser);
        }

        createProfileUseCase.createProfile(user.get().getGoogleId());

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

    @Data
    private static class GoogleTokenResponse {
        @JsonProperty("access_token")
        private String accessToken;
        @JsonProperty("expires_in")
        private Integer expiresIn;
        @JsonProperty("token_type")
        private String tokenType;
        @JsonProperty("id_token")
        private String idToken;
    }

    @Data
    private static class GoogleUserInfo {
        private String id;
        private String email;
        private String name;
        private String picture;
    }
}
