package eum.user.domain.past.repository;

import eum.user.domain.past.entity.UserBadge;
import eum.user.domain.past.entity.UserBadgeId;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserBadgeRepository extends JpaRepository<UserBadge, UserBadgeId> {
    Page<UserBadge> findByIdUserId(String userId, Pageable pageable);
}
