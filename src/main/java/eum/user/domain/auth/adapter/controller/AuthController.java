package eum.user.domain.auth.adapter.controller;

import eum.user.domain.auth.application.dto.request.RefreshTokenRequest;
import eum.user.domain.auth.application.dto.request.SignInRequest;
import eum.user.domain.auth.application.dto.request.SignUpRequest;
import eum.user.domain.auth.application.dto.response.AccessTokenResponse;
import eum.user.domain.auth.application.dto.response.SignInResponse;
import eum.user.domain.auth.application.dto.response.SignUpResponse;
import eum.user.domain.auth.application.usecase.*;
import eum.user.global.config.SecurityUtil;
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
    private final SignInUseCase signInUseCase;
    private final SignOutUseCase signOutUseCase;
    private final WithdrawUseCase withdrawUseCase;
    private final RefreshUseCase refreshUseCase;
    private final SecurityUtil securityUtil;

    @PostMapping("/signup")
    public ResponseEntity<ApiResponse<SignUpResponse>> signup(
            @RequestBody @Valid SignUpRequest signUpRequest
    ) {
        SignUpResponse response = signUpUseCase.signUp(signUpRequest);

        return ResponseEntity.ok(ApiResponse.ok(response));
    }

    @PostMapping("/signin")
    public ResponseEntity<ApiResponse<SignInResponse>> signin(
            @RequestBody @Valid SignInRequest signInRequest
    ) {
        SignInResponse response = signInUseCase.signIn(signInRequest);

        return ResponseEntity.ok(ApiResponse.ok(response));
    }

    @PostMapping("/signout")
    public ResponseEntity<Void> signout(
            @RequestBody @Valid RefreshTokenRequest refreshTokenRequest
    ) {
        String userId = securityUtil.getCurrentUserId();
        signOutUseCase.singOut(refreshTokenRequest, userId);

        return ResponseEntity.noContent().build();
    }

    @PostMapping("/refresh")
    public ResponseEntity<ApiResponse<AccessTokenResponse>> refresh(
            @RequestBody @Valid RefreshTokenRequest refreshTokenRequest
    ) {
        String userId = securityUtil.getCurrentUserId();
        AccessTokenResponse response = refreshUseCase.refreshAccessToken(refreshTokenRequest, userId);

        return ResponseEntity.ok(ApiResponse.ok(response));
    }

    @PostMapping("/withdraw")
    public ResponseEntity<Void> withdraw(
            @RequestBody @Valid RefreshTokenRequest refreshTokenRequest
    ) {
        String userId = securityUtil.getCurrentUserId();
        withdrawUseCase.withdraw(userId, refreshTokenRequest);

        return ResponseEntity.noContent().build();
    }
}
