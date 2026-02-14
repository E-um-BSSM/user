package eum.user.domain.profile.adapter.controller;

import eum.user.domain.profile.application.dto.request.ProfileRequest;
import eum.user.domain.profile.application.dto.response.ProfileListResponse;
import eum.user.domain.profile.application.dto.response.ProfileResponse;
import eum.user.domain.profile.application.usecase.GetProfileListUseCase;
import eum.user.domain.profile.application.usecase.GetProfileUseCase;
import eum.user.domain.profile.application.usecase.UpdateProfileUseCase;
import eum.user.global.dto.ApiResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/profiles")
public class ProfileController {

    private final GetProfileUseCase getProfileUseCase;
    private final GetProfileListUseCase getProfileListUseCase;
    private final UpdateProfileUseCase updateProfileUseCase;

    @GetMapping("/{username}")
    public ResponseEntity<ApiResponse<ProfileResponse>> profile(
            @PathVariable String username
    ) {
        ProfileResponse response = getProfileUseCase.getProfile(username);
        return ResponseEntity.ok(ApiResponse.ok(response));
    }

    @PatchMapping
    public ResponseEntity<Void> updateProfile(
            @RequestBody ProfileRequest request
    ) {
        String userId = (String)  SecurityContextHolder.getContext().getAuthentication().getPrincipal();

        updateProfileUseCase.updateProfile(userId, request);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/list")
    public ResponseEntity<ApiResponse<ProfileListResponse>> profileList() {
        ProfileListResponse response = getProfileListUseCase.getProfileList();
        return ResponseEntity.ok(ApiResponse.ok(response));
    }
}
