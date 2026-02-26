package eum.user.domain.auth.adapter.controller;

import eum.user.domain.auth.application.dto.request.*;
import eum.user.domain.auth.application.dto.response.AccessTokenResponse;
import eum.user.domain.auth.application.dto.response.SignInResponse;
import eum.user.domain.auth.application.dto.response.SignUpResponse;
import eum.user.domain.auth.application.usecase.*;
import eum.user.global.util.SecurityUtil;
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
    private final SendVerificationCodeUseCase sendVerificationCodeUseCase;
    private final VerifyEmailCodeUseCase verifyEmailCodeUseCase;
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
            @RequestBody @Valid RefreshTokenRequest refreshTokenRequest) {
        String userId = securityUtil.getCurrentUserId();
        signOutUseCase.singOut(refreshTokenRequest, userId);

        return ResponseEntity.noContent().build();
    }

    @PostMapping("/refresh")
    public ResponseEntity<ApiResponse<AccessTokenResponse>> refresh(
            @RequestBody @Valid RefreshTokenRequest refreshTokenRequest) {
        String userId = securityUtil.getCurrentUserId();
        AccessTokenResponse response = refreshUseCase.refreshAccessToken(refreshTokenRequest, userId);

        return ResponseEntity.ok(ApiResponse.ok(response));
    }

    @PostMapping("/withdraw")
    public ResponseEntity<Void> withdraw(
            @RequestBody @Valid RefreshTokenRequest refreshTokenRequest) {
        String userId = securityUtil.getCurrentUserId();
        withdrawUseCase.withdraw(userId, refreshTokenRequest);

        return ResponseEntity.noContent().build();
    }

    /**
     * 이메일 인증 코드 발송
     * POST /auth/email/send
     */
    @PostMapping("/email/send")
    public ResponseEntity<Void> sendVerificationCode(
            @RequestBody @Valid SendVerificationCodeRequest request
    ) {
        sendVerificationCodeUseCase.sendCode(request.email());

        return ResponseEntity.noContent().build();
    }

    /**
     * 이메일 인증 코드 확인
     * POST /auth/email/verify
     */
    @PostMapping("/email/verify")
    public ResponseEntity<Void> verifyEmailCode(
            @RequestBody @Valid VerifyEmailCodeRequest request
    ) {
        verifyEmailCodeUseCase.verify(request.email(), request.code());

        return ResponseEntity.noContent().build();
    }
}
