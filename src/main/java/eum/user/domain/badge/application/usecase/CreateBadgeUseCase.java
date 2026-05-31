package eum.user.domain.badge.application.usecase;

import eum.user.domain.badge.application.dto.request.BadgeRequest;
import eum.user.domain.badge.application.dto.response.BadgeIdResponse;
import eum.user.domain.badge.application.repository.BadgeRepository;
import eum.user.domain.badge.entity.UserBadge;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class CreateBadgeUseCase {

    private final BadgeRepository badgeRepository;

    @Transactional
    public BadgeIdResponse create(BadgeRequest request) {
        UserBadge badge = badgeRepository.save(request.toEntity());

        return BadgeIdResponse.from(badge);
    }
}
