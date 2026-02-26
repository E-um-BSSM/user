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
public class BsmController {

    private final BsmOauthConfig bsmOauthConfig;
    private final BsmAuthService bsmAuthService;
    private final BsmStateService bsmStateService;

    @GetMapping("/bsm/login")
    public ResponseEntity<ApiResponse<Map<String, String>>> bsmLoginRedirect(HttpServletRequest request) {
        String state = bsmStateService.issueState();

        String authorizeUrl = UriComponentsBuilder
                .fromHttpUrl("https://auth.bssm.app/oauth")
                .queryParam("clientId", bsmOauthConfig.getClientId())
                .queryParam("redirectURI", bsmOauthConfig.getRedirectUri())
                .queryParam("state", state)
                .build(true)
                .toUriString();

        ResponseCookie cookie = ResponseCookie.from("bsm_oauth_state", state)
                .httpOnly(true)
                .secure(isSecureRequest(request))
                .sameSite("Lax")
                .path("/")
                .maxAge(Duration.ofMinutes(5))
                .build();

        return ResponseEntity.ok()
                .header("Set-Cookie", cookie.toString())
                .body(ApiResponse.ok(Map.of("redirect_url", authorizeUrl)));
    }

    @GetMapping("/bsm")
    public ResponseEntity<?> bsmLogin(
            @RequestParam(value = "code", required = false) String authCode,
            @RequestParam(value = "state", required = false) String state,
            @CookieValue(value = "bsm_oauth_state", required = false) String cookieState,
            @RequestHeader(value = "Accept", required = false) String accept,
            @RequestHeader(value = "X-Requested-With", required = false) String requestedWith,
            @RequestHeader(value = "Sec-Fetch-Mode", required = false) String secFetchMode
    ) {
        if (isBrowserNavigationRequest(accept, requestedWith, secFetchMode)) {
            URI location = UriComponentsBuilder.fromUriString(bsmOauthConfig.getFrontendCallbackUrl())
                    .queryParamIfPresent("code", Optional.ofNullable(authCode))
                    .queryParamIfPresent("state", Optional.ofNullable(state))
                    .build(true)
                    .toUri();

            return ResponseEntity.status(HttpStatus.FOUND)
                    .location(location)
                    .build();
        }

        if (authCode == null || authCode.isBlank()) {
            throw new BadRequestException("BSM OAuth code is required");
        }
        if (state == null || state.isBlank()) {
            throw new BadRequestException("BSM OAuth state is required");
        }

        return ResponseEntity.ok(ApiResponse.ok(bsmAuthService.bsmLogin(authCode, state, cookieState)));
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

    private boolean isSecureRequest(HttpServletRequest request) {
        String forwardedProto = request.getHeader("X-Forwarded-Proto");
        if (forwardedProto != null) {
            return forwardedProto.contains("https");
        }
        return request.isSecure();
    }
}
