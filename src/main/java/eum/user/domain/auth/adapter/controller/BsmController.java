package eum.user.domain.auth.adapter.controller;

import eum.user.domain.auth.application.dto.request.BsmUserSyncRequest;
import eum.user.domain.auth.application.dto.response.SignInResponse;
import eum.user.domain.auth.application.usecase.BsmAuthService;
import eum.user.domain.auth.application.usecase.BsmStateService;
import eum.user.global.config.BsmOauthConfig;
import eum.user.global.dto.ApiResponse;
import eum.user.global.exception.BadRequestException;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.util.UriComponentsBuilder;

import java.net.URI;
import java.time.Duration;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
@Slf4j
public class BsmController {

    private final BsmOauthConfig bsmOauthConfig;
    private final BsmAuthService bsmAuthService;
    private final BsmStateService bsmStateService;

    @GetMapping("/bsm/login")
    public ResponseEntity<?> bsmLoginRedirect(
            @RequestHeader(value = "Accept", required = false) String accept,
            @RequestHeader(value = "X-Requested-With", required = false) String requestedWith,
            @RequestHeader(value = "Sec-Fetch-Mode", required = false) String secFetchMode
    ) {
        String state = bsmStateService.issueState();

        String authorizeUrl = UriComponentsBuilder
                .fromHttpUrl("https://auth.bssm.app/oauth")
                .queryParam("clientId", bsmOauthConfig.getClientId())
                .queryParam("redirectURI", bsmOauthConfig.getRedirectUri())
                .queryParam("state", state)
                .build(true)
                .toUriString();

        ResponseCookie.ResponseCookieBuilder cookieBuilder = ResponseCookie.from("bsm_oauth_state", state)
                .httpOnly(true)
                .secure(true)
                .sameSite("None")
                .path("/auth/bsm")
                .maxAge(Duration.ofMinutes(5));
        String cookieDomain = resolveCookieDomain();
        if (cookieDomain != null) {
            cookieBuilder.domain(cookieDomain);
        }
        ResponseCookie cookie = cookieBuilder.build();

        if (isBrowserNavigationRequest(accept, requestedWith, secFetchMode)) {
            return ResponseEntity.status(HttpStatus.FOUND)
                    .header("Set-Cookie", cookie.toString())
                    .location(URI.create(authorizeUrl))
                    .build();
        }

        return ResponseEntity.ok()
                .header("Set-Cookie", cookie.toString())
                .body(ApiResponse.ok(Map.of("redirect_url", authorizeUrl)));
    }

    @GetMapping("/bsm")
    public ResponseEntity<?> bsmLogin(
            @RequestParam(value = "code", required = false) String authCode,
            @RequestParam(value = "state", required = false) String state,
            @CookieValue(value = "bsm_oauth_state", required = false) String cookieState,
            HttpServletRequest request,
            @RequestHeader(value = "Accept", required = false) String accept,
            @RequestHeader(value = "X-Requested-With", required = false) String requestedWith,
            @RequestHeader(value = "Sec-Fetch-Mode", required = false) String secFetchMode
    ) {
        String effectiveState = (state == null || state.isBlank()) ? cookieState : state;

        if (isBrowserNavigationRequest(accept, requestedWith, secFetchMode)) {
            URI location = UriComponentsBuilder.fromUriString(bsmOauthConfig.getFrontendCallbackUrl())
                    .queryParamIfPresent("code", Optional.ofNullable(authCode))
                    .queryParamIfPresent("state", Optional.ofNullable(effectiveState))
                    .build(true)
                    .toUri();

            return ResponseEntity.status(HttpStatus.FOUND)
                    .location(location)
                    .build();
        }

        if (authCode == null || authCode.isBlank()) {
            logOAuthFailureContext(request, authCode, state, cookieState, "code_missing");
            throw new BadRequestException("BSM OAuth code is required");
        }
        if (effectiveState == null || effectiveState.isBlank()) {
            logOAuthFailureContext(request, authCode, state, cookieState, "state_missing");
            throw new BadRequestException("state_missing");
        }

        try {
            return ResponseEntity.ok(ApiResponse.ok(bsmAuthService.bsmLogin(authCode, effectiveState, cookieState)));
        } catch (BadRequestException e) {
            logOAuthFailureContext(request, authCode, state, cookieState, e.getMessage());
            throw e;
        }
    }

    @PostMapping("/sync/bsm")
    public ResponseEntity<ApiResponse<SignInResponse>> syncBsm(
            @RequestBody @Valid BsmUserSyncRequest request
    ) {
        return ResponseEntity.ok(ApiResponse.ok(bsmAuthService.syncBsmUser(request)));
    }

    private boolean isBrowserNavigationRequest(String accept, String requestedWith, String secFetchMode) {
        if ("XMLHttpRequest".equalsIgnoreCase(requestedWith)) {
            return false;
        }
        if (accept != null && accept.contains("application/json")) {
            return false;
        }
        if ("navigate".equalsIgnoreCase(secFetchMode)) {
            return true;
        }
        return accept != null && accept.contains("text/html");
    }

    private String resolveCookieDomain() {
        String configured = bsmOauthConfig.getStateCookieDomain();
        if (configured == null || configured.isBlank()) {
            return null;
        }
        return configured;
    }

    private void logOAuthFailureContext(
            HttpServletRequest request,
            String code,
            String state,
            String cookieState,
            String reason
    ) {
        String origin = request.getHeader("Origin");
        String referer = request.getHeader("Referer");
        String cookieHeader = request.getHeader("Cookie");
        String host = request.getHeader("Host");

        log.warn(
                "BSM OAuth callback rejected reason={} host={} origin={} referer={} cookie_header_present={} code_present={} state_present={} cookie_state={}",
                reason,
                host,
                origin,
                referer,
                cookieHeader != null && !cookieHeader.isBlank(),
                code != null && !code.isBlank(),
                state != null && !state.isBlank(),
                maskState(cookieState)
        );
    }

    private String maskState(String state) {
        if (state == null || state.isBlank()) {
            return "empty";
        }
        if (state.length() <= 8) {
            return "****";
        }
        return state.substring(0, 4) + "..." + state.substring(state.length() - 4);
    }
}
