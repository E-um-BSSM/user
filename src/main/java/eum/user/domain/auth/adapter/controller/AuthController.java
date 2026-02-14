package eum.user.domain.auth.adapter.controller;

import eum.user.domain.auth.application.dto.request.BsmUserSyncRequest;
import eum.user.domain.auth.application.dto.request.SignUpRequest;
import eum.user.domain.auth.application.dto.response.SignInResponse;
import eum.user.domain.auth.application.dto.response.SignUpResponse;
import eum.user.domain.auth.application.usecase.SignUpUseCase;
import eum.user.global.dto.ApiResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {

    private final SignUpUseCase signUpUseCase;

    @PostMapping("/signup")
    public ResponseEntity<ApiResponse<SignUpResponse>> signup(
            @RequestBody @Valid SignUpRequest signUpRequest
    ) {
        SignUpResponse response = signUpUseCase.signUp(signUpRequest);

        return ResponseEntity.ok(ApiResponse.ok(response));
    }

    @GetMapping("/bsm/login")
    public ResponseEntity<Void> bsmLoginRedirect() {
        String url = String.format(
                "https://auth.bssm.app/oauth?clientId=%s&redirectURI=%s",
                bsmOauthConfig.getClientId(),
                bsmOauthConfig.getRedirectUri());
        return ResponseEntity.status(302)
                .location(java.net.URI.create(url))
                .build();
    }

    @GetMapping("/bsm")
    public ResponseEntity<ApiResponse<SignInResponse>> bsmLogin(
            @RequestParam("code") String authCode
    ) {
        return ResponseEntity.ok(ApiResponse.ok(authService.bsmLogin(authCode)));
    }

    @PostMapping("/sync/bsm")
    public ResponseEntity<ApiResponse<SignInResponse>> syncBsm(
            @RequestBody @Valid BsmUserSyncRequest request
    ) {
        return ResponseEntity.ok(ApiResponse.ok(authService.syncBsmUser(request)));
    }
}
