package eum.user.domain.auth.application.repository;

import eum.user.domain.auth.entity.User;
import jakarta.validation.constraints.NotNull;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, String> {
    Optional<User> findByGoogleId(String googleId);

    Optional<User> findByUsername(String uniqueUsername);

    Optional<User> findByEmail(@NotNull String email);
}
