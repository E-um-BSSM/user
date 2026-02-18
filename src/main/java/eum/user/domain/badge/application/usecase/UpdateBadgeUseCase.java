package eum.user.domain.badge.application.usecase;

import eum.user.domain.auth.application.repository.UserRepository;
import eum.user.domain.badge.application.dto.request.BadgeRequest;
import eum.user.domain.badge.application.dto.request.BadgeStatusRequest;
import eum.user.domain.badge.application.repository.BadgeRepository;
import eum.user.global.constclass.EquippedBadge;
import eum.user.global.exception.BadgeNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class UpdateBadgeUseCase {

    private final BadgeRepository badgeRepository;
    private final UserRepository userRepository;

    @Transactional
    public void update(BadgeRequest request, BadgeStatusRequest statusRequest) {
        if (badgeRepository.findById(request.toIdEntity()).isPresent()) {
            if (statusRequest.equip()) {
                userRepository.findById(request.userId()).ifPresent(user -> {
                    user.setEquippedBadge(EquippedBadge.fromId(request.badgeId()));
                });
            }else {
                userRepository.findById(request.userId()).ifPresent(user -> {
                    user.setEquippedBadge(EquippedBadge.STARTER);
                });
            }
        }else {
            throw new BadgeNotFoundException("Badge not found");
        }
    }
}
