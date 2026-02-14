package eum.user.domain.profile.application.repository;

import eum.user.domain.profile.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UserRepository extends JpaRepository<User, String> {
    Optional<User> findByEmail(String email);

    Optional<User> findByUsername(String username);

    Optional<User> findByBsmId(String bsmId);

    Optional<User> findByUserId (String userId);
}
