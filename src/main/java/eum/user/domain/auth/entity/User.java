package eum.user.domain.auth.entity;

import eum.user.global.constclass.EquippedBadge;
import eum.user.global.constclass.SystemRole;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.ColumnDefault;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "users")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor(access = AccessLevel.PRIVATE)
@Builder
@Getter
public class User {

    @Id
    private String id; // 사용자 아이디

    @Column(nullable = false)
    private String username; // 사용자명

    private String phone; // 전화번호

    @Column(nullable = false, unique = true)
    private String email; // 이메일

    @Column(nullable = false)
    private String password; // 비밀번호

    @ColumnDefault("1000")
    @Column(nullable = false)
    @Builder.Default
    private Long strength = 1000L; // 내공

    @Column(name = "system_role", nullable = false)
    @Enumerated(EnumType.STRING)
    @Builder.Default
    private SystemRole systemRole = SystemRole.STUDENT; // 계정 역할

    @Column(name = "google_id")
    private String googleId; // Google OAuth 연동용 아이디

    @Column(name = "auth_provider")
    private String authProvider; // 로그인한 방법

    @Column(name = "created_at", nullable = false, updatable = false)
    @CreationTimestamp
    @Builder.Default
    private LocalDateTime createdAt = LocalDateTime.now();

    @ColumnDefault("0")
    @Column(nullable = false)
    @Builder.Default
    private Long currency = 0L; // 재화

    @Column(name = "daily_compensation_at")
    private LocalDateTime dailyCompensationAt;

    @Column(name = "equipped_badge")
    @Enumerated(EnumType.STRING)
    @Builder.Default
    private EquippedBadge equippedBadge = EquippedBadge.STARTER; // 착용 장비

    public void equipBadge(EquippedBadge badge) {
        this.equippedBadge = badge;
    }
}
