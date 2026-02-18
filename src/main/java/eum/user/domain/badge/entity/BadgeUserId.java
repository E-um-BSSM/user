package eum.user.domain.badge.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.io.Serializable;

@Embeddable
@NoArgsConstructor
@AllArgsConstructor
@Getter
public class BadgeUserId implements Serializable {

    @Column(name = "user_id")
    private String userId;

    @Column(name = "badge_id")
    private Long badgeId;
}
