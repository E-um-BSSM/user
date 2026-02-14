package eum.user.domain.past.repository;

import eum.user.domain.past.entity.UserItem;
import eum.user.domain.past.entity.UserItemId;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;


public interface UserItemRepository extends JpaRepository<UserItem, UserItemId> {
    Page<UserItem> findByIdUserId(String userId, Pageable pageable);
}
