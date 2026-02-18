package eum.user.global.constclass;

import eum.user.global.exception.BadgeNotFoundException;

import java.util.Arrays;

public enum EquippedBadge {
    STARTER(1L),
    ROOKIE(2L),
    MASTER(3L),
    NOOB(4L),
    SUPERMAN(5L);

    private Long id;

    EquippedBadge(Long id) {
        this.id = id;
    }

    public static EquippedBadge fromId(Long id) {
        return Arrays.stream(values()).filter(type -> type.id.equals(id)).findFirst().orElseThrow(() -> new BadgeNotFoundException("Invalid BadgeId: " + id));
    }
}
