package eum.user.domain.auth.application.usecase;

import eum.user.global.config.SecurityProperties;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.util.concurrent.TimeUnit;

@Service
@RequiredArgsConstructor
public class RateLimitService {

    private final RedisTemplate<String, String> redisTemplate;
    private final SecurityProperties securityProperties;

    private static final String RATE_LIMIT_PREFIX = "rate_limit:login:";

    public boolean isRateLimited(String identifier) {
        String key = RATE_LIMIT_PREFIX + identifier;
        String attempts = redisTemplate.opsForValue().get(key);

        if (attempts == null) {
            return false;
        }

        return Integer.parseInt(attempts) >= securityProperties.getRateLimit().getLoginAttempts();
    }

    public void incrementLoginAttempt(String identifier) {
        String key = RATE_LIMIT_PREFIX + identifier;
        Long increment = redisTemplate.opsForValue().increment(key);

        if (increment != null && increment == 1) {
            redisTemplate.expire(key, securityProperties.getRateLimit().getDuration(), TimeUnit.MILLISECONDS);
        }
    }

    public void resetLoginAttempts(String identifier) {
        String key = RATE_LIMIT_PREFIX + identifier;
        redisTemplate.delete(key);
    }

    public int getRemainingAttempts(String identifier) {
        String key = RATE_LIMIT_PREFIX + identifier;
        String attempts = redisTemplate.opsForValue().get(key);

        if (attempts == null) {
            return securityProperties.getRateLimit().getLoginAttempts();
        }

        int currentAttempts = Integer.parseInt(attempts);
        return Math.max(0, securityProperties.getRateLimit().getLoginAttempts() - currentAttempts);
    }
}
