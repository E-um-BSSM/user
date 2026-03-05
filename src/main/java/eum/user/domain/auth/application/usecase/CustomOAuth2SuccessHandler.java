package eum.user.domain.auth.application.usecase;

import eum.user.domain.auth.application.repository.TokenRepository;
import eum.user.domain.auth.application.repository.UserRepository;
import eum.user.domain.auth.entity.User;
import eum.user.global.config.JwtProperties;
import eum.user.global.security.AccountLockService;
import eum.user.global.security.HttpCookieOAuth2AuthorizationRequestRepository;
import eum.user.global.security.RateLimitService;
import eum.user.global.util.JwtUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.security.web.authentication.SimpleUrlAuthenticationSuccessHandler;
import org.springframework.stereotype.Component;
import org.springframework.web.util.UriComponentsBuilder;

import java.io.IOException;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Date;
import java.util.Optional;

@Slf4j
@Component
@RequiredArgsConstructor
public class CustomOAuth2SuccessHandler extends SimpleUrlAuthenticationSuccessHandler {

    private final UserRepository userRepository;
    private final TokenRepository tokenRepository;
    private final JwtUtil jwtUtil;
    private final AccountLockService accountLockService;
    private final RateLimitService rateLimitService;
    private final JwtProperties jwtProperties;
    private final HttpCookieOAuth2AuthorizationRequestRepository authorizationRequestRepository;

    @Value("${app.auth.frontend-callback-url}")
    private String frontendCallbackUrl;

    @Override
    public void onAuthenticationSuccess(HttpServletRequest request, HttpServletResponse response,
            Authentication authentication) throws IOException, ServletException {
        clearAuthenticationAttributes(request, response);
        OAuth2User oAuth2User = (OAuth2User) authentication.getPrincipal();
        String googleId = (String) oAuth2User.getAttributes().get("sub");
        String email = (String) oAuth2User.getAttributes().get("email");

        accountLockService.resetFailedAttempts(email);
        rateLimitService.resetLoginAttempts(email);

        Optional<User> optionalUser = userRepository.findByGoogleId(googleId);
        if (optionalUser.isEmpty()) {
            log.error("Google user not found after OAuth2 success, googleId: {}", googleId);
            response.sendRedirect(UriComponentsBuilder.fromUriString(frontendCallbackUrl)
                    .queryParam("error", "user_not_found")
                    .build().toUriString());
            return;
        }

        User user = optionalUser.get();
        String accessToken = jwtUtil.generateAccessToken(user.getId(), user.getEmail());
        String refreshToken = jwtUtil.generateRefreshToken(user.getId());

        tokenRepository.saveRefreshToken(user.getId(), refreshToken, jwtProperties.getRefreshExpiration());

        Date expirationDate = jwtUtil.getExpirationDateFromToken(accessToken);
        String expiresIn = LocalDateTime.ofInstant(expirationDate.toInstant(), ZoneId.systemDefault())
                .format(DateTimeFormatter.ISO_DATE_TIME);

        String redirectUrl = UriComponentsBuilder.fromUriString(frontendCallbackUrl)
                .queryParam("access_token", accessToken)
                .queryParam("refresh_token", refreshToken)
                .queryParam("expires_in", expiresIn)
                .build().toUriString();

        getRedirectStrategy().sendRedirect(request, response, redirectUrl);
    }

    protected void clearAuthenticationAttributes(HttpServletRequest request, HttpServletResponse response) {
        super.clearAuthenticationAttributes(request);
        authorizationRequestRepository.removeAuthorizationRequestCookies(request, response);
    }
}
