package eum.user.domain.badge.application.repository;

import eum.user.domain.badge.application.dto.response.BadgeFullResponse;
import eum.user.domain.badge.entity.BadgeUserId;
import eum.user.domain.badge.entity.UserBadge;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface BadgeRepository extends JpaRepository<UserBadge, BadgeUserId> {

    @Query("""
    select new eum.user.domain.badge.application.dto.response.BadgeFullResponse(
        b.name,
        b.description,
        ub.earnedAt
    )
    from UserBadge ub
    join Badge b on ub.id.badgeId = b.id
    where ub.id.userId = :userId
""")
    List<BadgeFullResponse> findBadgesByUserId(String userId);

}
