package eum.user.domain.past.controller;

import eum.user.domain.past.dto.request.*;
import eum.user.domain.past.dto.response.*;
import eum.user.domain.past.service.AuthService;
import eum.user.global.config.BsmOauthConfig;
import eum.user.global.dto.ApiResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;
    private final BsmOauthConfig bsmOauthConfig;

    @PostMapping("/signup")
    public ResponseEntity<ApiResponse<SignUpResponse>> signUp(@RequestBody SignUpRequest request) {
        return ResponseEntity.ok(ApiResponse.ok(authService.signUp(request)));
    }

    @PostMapping("/signin")
    public ResponseEntity<ApiResponse<SignInResponse>> signIn(@RequestBody SignInRequest request) {
        return ResponseEntity.ok(ApiResponse.ok(authService.signIn(request)));
    }

    @PostMapping("/signout")
    public ResponseEntity<ApiResponse<SignOutResponse>> signOut(@RequestBody SignOutRequest request) {
        return ResponseEntity.ok(ApiResponse.ok(authService.signOut(request)));
    }

    @PostMapping("/refresh")
    public ResponseEntity<ApiResponse<RefreshResponse>> refresh(@RequestBody RefreshRequest request) {
        return ResponseEntity.ok(ApiResponse.ok(authService.refresh(request)));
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
    public ResponseEntity<ApiResponse<SignInResponse>> bsmLogin(@RequestParam("code") String authCode) {
        return ResponseEntity.ok(ApiResponse.ok(authService.bsmLogin(authCode)));
    }

    @PostMapping("/withdraw")
    public ResponseEntity<ApiResponse<WithdrawResponse>> withdraw(Authentication auth,
                                                                  @RequestBody SignOutRequest request) {
        return ResponseEntity.ok(ApiResponse.ok(authService.withdraw(auth.getName(), request)));
    }

    @PostMapping("/sync/bsm")
    public ResponseEntity<ApiResponse<SignInResponse>> syncBsm(@RequestBody BsmUserSyncRequest request) {
        return ResponseEntity.ok(ApiResponse.ok(authService.syncBsmUser(request)));
    }
}
