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
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.util.UriComponentsBuilder;

import java.net.URI;
import java.util.Optional;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class BsmController {

    private final BsmOauthConfig bsmOauthConfig;
    private final BsmAuthService bsmAuthService;
    private final BsmStateService bsmStateService;

    @GetMapping("/bsm/login")
    public ResponseEntity<Void> bsmLoginRedirect() {
        String state = bsmStateService.issueState();

        URI location = UriComponentsBuilder
                .fromHttpUrl("https://auth.bssm.app/oauth")
                .queryParam("clientId", bsmOauthConfig.getClientId())
                .queryParam("redirectURI", bsmOauthConfig.getRedirectUri())
                .queryParam("state", state)
                .build(true)
                .toUri();

        return ResponseEntity.status(HttpStatus.FOUND)
                .location(location)
                .build();
    }

    @GetMapping("/bsm")
    public ResponseEntity<?> bsmLogin(
            @RequestParam(value = "code", required = false) String authCode,
            @RequestParam(value = "state", required = false) String state,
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

        return ResponseEntity.ok(ApiResponse.ok(bsmAuthService.bsmLogin(authCode, state)));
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
}
