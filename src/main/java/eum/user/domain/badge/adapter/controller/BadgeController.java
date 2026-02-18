package eum.user.domain.badge.adapter.controller;

import eum.user.domain.badge.application.dto.request.BadgeRequest;
import eum.user.domain.badge.application.dto.request.BadgeStatusRequest;
import eum.user.domain.badge.application.dto.response.BadgeFullListResponse;
import eum.user.domain.badge.application.dto.response.BadgeIdResponse;
import eum.user.domain.badge.application.usecase.CreateBadgeUseCase;
import eum.user.domain.badge.application.usecase.GetBadgeListUseCase;
import eum.user.domain.badge.application.usecase.UpdateBadgeUseCase;
import eum.user.global.dto.ApiResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/badges")
@RequiredArgsConstructor
public class BadgeController {

    private final CreateBadgeUseCase createBadgeUseCase;
    private final GetBadgeListUseCase getBadgeListUseCase;
    private final UpdateBadgeUseCase updateBadgeUseCase;

    @PostMapping("/{badgeId}")
    public ResponseEntity<ApiResponse<BadgeIdResponse>> registerBadge(
            @PathVariable Long badgeId
    ) {
        String userId = SecurityContextHolder.getContext().getAuthentication().getName();

        BadgeRequest request = new BadgeRequest(badgeId, userId);

        BadgeIdResponse response = createBadgeUseCase.create(request);

        return ResponseEntity.ok(ApiResponse.ok(response));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<BadgeFullListResponse>> getAllBadges() {
        String userId = SecurityContextHolder.getContext().getAuthentication().getName();

        BadgeFullListResponse response = getBadgeListUseCase.getList(userId);

        return ResponseEntity.ok(ApiResponse.ok(response));
    }

    @PatchMapping("/{badgeId}/status")
    public ResponseEntity<Void> updateBadges(
            @PathVariable Long badgeId,
            @RequestBody @Valid BadgeStatusRequest statusRequest
    ) {
        String userId = SecurityContextHolder.getContext().getAuthentication().getName();

        BadgeRequest request = new BadgeRequest(badgeId, userId);

        updateBadgeUseCase.update(request, statusRequest);

        return ResponseEntity.noContent().build();
    }
}
