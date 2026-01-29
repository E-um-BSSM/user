package eum.user.domain.controller;

import eum.user.domain.dto.reponse.BadgeResponse;
import eum.user.domain.dto.reponse.ItemSearchResponse;
import eum.user.domain.dto.reponse.ProfileResponse;
import eum.user.domain.dto.reponse.RandomBoxResponse;
import eum.user.domain.dto.request.ItemEquipmentRequest;
import eum.user.domain.dto.request.ProfileRequest;
import eum.user.domain.dto.request.TransferRequest;
import eum.user.domain.service.BadgeService;
import eum.user.domain.service.ItemService;
import eum.user.domain.service.ProfileService;
import eum.user.domain.service.TransactionService;
import eum.user.global.dto.ApiResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping
@RequiredArgsConstructor
public class UserController {

    private final BadgeService badgeService;
    private final ProfileService profileService;
    private final ItemService itemService;
    private final TransactionService transactionService;

    @GetMapping("/users/badges")
    public ResponseEntity<ApiResponse<Page<BadgeResponse>>> badges(
            Pageable pageable
    ) {
        return ResponseEntity.ok(ApiResponse.ok(badgeService.listBadges(pageable)));
    }

    @PostMapping("/users/badges/{badgeId}")
    public ResponseEntity<ApiResponse<Void>> registerBadge(
            @PathVariable Long badgeId
    ) {
        badgeService.registerBadge(badgeId);
        return ResponseEntity.ok(ApiResponse.ok(null));
    }

    @PostMapping("/users/badges/{badgeId}/equip")
    public ResponseEntity<ApiResponse<Void>> equipBadge(
            @PathVariable Long badgeId
    ) {
        badgeService.equipBadge(badgeId);
        return ResponseEntity.ok(ApiResponse.ok(null));
    }

    @PostMapping("/users/badges/{badgeId}/release")
    public ResponseEntity<ApiResponse<Void>> releaseBadge(
            @PathVariable Long badgeId
    ) {
        badgeService.releaseBadge(badgeId);
        return ResponseEntity.ok(ApiResponse.ok(null));
    }

    @GetMapping("/profiles/{username}")
    public ResponseEntity<ApiResponse<ProfileResponse>> profile(
            @PathVariable String username
    ) {
        return ResponseEntity.ok(ApiResponse.ok(profileService.getProfile(username)));
    }

    @PatchMapping("/profiles")
    public ResponseEntity<ApiResponse<ProfileResponse>> updateProfile(
            @RequestBody ProfileRequest request
    ) {
        return ResponseEntity.ok(ApiResponse.ok(profileService.updateProfile(request)));
    }

    @GetMapping("/profiles/list")
    public ResponseEntity<ApiResponse<Page<ProfileResponse>>> profileList(
            Pageable pageable
    ) {
        return ResponseEntity.ok(ApiResponse.ok(profileService.listProfiles(pageable)));
    }

    @GetMapping("/items")
    public ResponseEntity<ApiResponse<Page<ItemSearchResponse>>> items(
            Pageable pageable
    ) {
        return ResponseEntity.ok(ApiResponse.ok(itemService.listItems(pageable)));
    }

    @PostMapping("/items/{itemId}")
    public ResponseEntity<ApiResponse<Void>> equipItem(
            @PathVariable Long itemId, @RequestBody ItemEquipmentRequest request
    ) {
        itemService.equipItem(itemId, request);
        return ResponseEntity.ok(ApiResponse.ok(null));
    }

    @PostMapping("/items/randomboxs/{boxId}")
    public ResponseEntity<ApiResponse<RandomBoxResponse>> openRandomBox(
            @PathVariable Long boxId
    ) {
        return ResponseEntity.ok(ApiResponse.ok(itemService.openRandomBox(boxId)));
    }

    @PostMapping("/transactions/transfer")
    public ResponseEntity<ApiResponse<Void>> transfer(
            @RequestBody TransferRequest request
    ) {
        transactionService.transfer(request);
        return ResponseEntity.ok(ApiResponse.ok(null));
    }

    @PostMapping("/transaction/daily")
    public ResponseEntity<ApiResponse<Void>> daily() {
        transactionService.giveDaily();
        return ResponseEntity.ok(ApiResponse.ok(null));
    }
}
