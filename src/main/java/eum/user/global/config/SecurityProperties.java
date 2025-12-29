package eum.user.global.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Component
@ConfigurationProperties(prefix = "security")
@Getter
@Setter
public class SecurityProperties {
    private Integer maxLoginAttempts;
    private Long accountLockDuration;
    private RateLimit rateLimit;

    @Getter
    @Setter
    public static class RateLimit {
        private Integer loginAttempts;
        private Long duration;
    }
}
