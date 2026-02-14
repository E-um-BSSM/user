package eum.user.domain.past.repository;

import eum.user.domain.past.entity.Item;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ItemRepository extends JpaRepository<Item, Long> {
}
