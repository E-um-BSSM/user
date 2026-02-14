package eum.user.domain.past.controller;

import eum.user.domain.past.dto.request.ItemEquipmentRequest;
import eum.user.domain.profile.application.dto.request.ProfileRequest;
import eum.user.domain.past.dto.request.TransferRequest;
import eum.user.domain.past.dto.response.*;
import eum.user.domain.past.service.BadgeService;
import eum.user.domain.past.service.ItemService;
import eum.user.domain.past.service.ProfileService;
import eum.user.domain.past.service.TransactionService;
import eum.user.domain.profile.application.dto.response.ProfileListResponse;
import eum.user.domain.profile.application.dto.response.ProfileResponse;
import eum.user.global.dto.ApiResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping
@RequiredArgsConstructor
public class UserController {

    private final BadgeService badgeService;
    private final ProfileService profileService;
    private final ItemService itemService;
    private final TransactionService transactionService;

    @GetMapping("/users/badges")
    public ResponseEntity<ApiResponse<Page<BadgeResponse>>> badges(Authentication auth, Pageable pageable) {
        return ResponseEntity.ok(ApiResponse.ok(badgeService.listBadges(auth.getName(), pageable)));
    }

    @PostMapping("/users/badges/{badgeId}")
    public ResponseEntity<ApiResponse<Void>> registerBadge(Authentication auth,
                                                           @PathVariable("badgeId") Long badgeId) {
        badgeService.registerBadge(auth.getName(), badgeId);
        return ResponseEntity.ok(ApiResponse.ok(null));
    }

    @PostMapping("/users/badges/{badgeId}/equip")
    public ResponseEntity<ApiResponse<Void>> equipBadge(Authentication auth,
                                                        @PathVariable("badgeId") Long badgeId) {
        badgeService.equipBadge(auth.getName(), badgeId);
        return ResponseEntity.ok(ApiResponse.ok(null));
    }

    @PostMapping("/users/badges/{badgeId}/release")
    public ResponseEntity<ApiResponse<Void>> releaseBadge(Authentication auth,
                                                          @PathVariable("badgeId") Long badgeId) {
        badgeService.releaseBadge(auth.getName(), badgeId);
        return ResponseEntity.ok(ApiResponse.ok(null));
    }

    @GetMapping("/profiles/{username}")
    public ResponseEntity<ApiResponse<ProfileResponse>> profile(
            @PathVariable String username
    ) {
        ProfileResponse response = profileService.getProfile(username);
        return ResponseEntity.ok(ApiResponse.ok(response));
    }

    @PatchMapping("/profiles")
    public ResponseEntity<Void> updateProfile(
            @RequestBody ProfileRequest request
    ) {
        String userId = (String)  SecurityContextHolder.getContext().getAuthentication().getPrincipal();

        profileService.updateProfile(userId, request);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/profiles/list")
    public ResponseEntity<ApiResponse<ProfileListResponse>> profileList() {
        ProfileListResponse response = profileService.getProfileList();
        return ResponseEntity.ok(ApiResponse.ok(response));
    }

    @GetMapping("/items")
    public ResponseEntity<ApiResponse<Page<ItemSearchResponse>>> items(Authentication auth, Pageable pageable) {
        return ResponseEntity.ok(ApiResponse.ok(itemService.listItems(auth.getName(), pageable)));
    }

    @PostMapping("/items/{itemId}")
    public ResponseEntity<ApiResponse<Void>> equipItem(Authentication auth,
                                                      @PathVariable("itemId") Long itemId,
                                                      @RequestBody ItemEquipmentRequest request) {
        itemService.equipItem(auth.getName(), itemId, request);
        return ResponseEntity.ok(ApiResponse.ok(null));
    }

    @PostMapping("/items/randomboxs/{boxId}")
    public ResponseEntity<ApiResponse<RandomBoxResponse>> openRandomBox(Authentication auth,
                                                                        @PathVariable("boxId") Long boxId) {
        return ResponseEntity.ok(ApiResponse.ok(itemService.openRandomBox(auth.getName(), boxId)));
    }

    @PostMapping("/transactions/transfer")
    public ResponseEntity<ApiResponse<Void>> transfer(Authentication auth,
                                                      @RequestBody TransferRequest request) {
        transactionService.transfer(auth.getName(), request);
        return ResponseEntity.ok(ApiResponse.ok(null));
    }

    @PostMapping("/transaction/daily")
    public ResponseEntity<ApiResponse<Void>> daily(Authentication auth) {
        transactionService.giveDaily(auth.getName());
        return ResponseEntity.ok(ApiResponse.ok(null));
    }
}
