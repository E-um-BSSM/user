package eum.user.domain.repository;

import eum.user.domain.entity.Item;
import eum.user.domain.entity.UserItem;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ItemRepository extends JpaRepository<Item, Long> {
}
