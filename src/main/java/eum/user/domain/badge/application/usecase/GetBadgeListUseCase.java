package eum.user.domain.badge.application.usecase;

import eum.user.domain.badge.application.dto.response.BadgeFullListResponse;
import eum.user.domain.badge.application.dto.response.BadgeFullResponse;
import eum.user.domain.badge.application.repository.BadgeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class GetBadgeListUseCase {

    private final BadgeRepository badgeRepository;

    @Transactional(readOnly = true)
    public BadgeFullListResponse getList(String userId) {
        List<BadgeFullResponse> badgeList = badgeRepository.findBadgesByUserId(userId);
        return BadgeFullListResponse.from(badgeList);
    }
}
