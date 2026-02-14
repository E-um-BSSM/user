package eum.user.domain.auth.application.repository;

import eum.user.domain.auth.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByBsmId(String s);

    Optional<Object> findByUsername(String uniqueUsername);
}
