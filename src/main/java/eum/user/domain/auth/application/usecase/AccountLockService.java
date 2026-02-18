package eum.user.domain.auth.application.usecase;

import eum.user.global.config.SecurityProperties;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.util.concurrent.TimeUnit;

@Service
@RequiredArgsConstructor
public class AccountLockService {

    private final RedisTemplate<String, String> redisTemplate;
    private final SecurityProperties securityProperties;

    private static final String LOCK_PREFIX = "account_lock:";
    private static final String FAILED_ATTEMPTS_PREFIX = "failed_attempts:";

    public boolean isAccountLocked(String email) {
        String key = LOCK_PREFIX + email;
        return Boolean.TRUE.equals(redisTemplate.hasKey(key));
    }

    public void lockAccount(String email) {
        String key = LOCK_PREFIX + email;
        redisTemplate.opsForValue().set(
                key,
                "locked",
                securityProperties.getAccountLockDuration(),
                TimeUnit.MILLISECONDS
        );
    }

    public void unlockAccount(String email) {
        String lockKey = LOCK_PREFIX + email;
        String attemptsKey = FAILED_ATTEMPTS_PREFIX + email;
        redisTemplate.delete(lockKey);
        redisTemplate.delete(attemptsKey);
    }

    public void recordFailedAttempt(String email) {
        String key = FAILED_ATTEMPTS_PREFIX + email;
        Long attempts = redisTemplate.opsForValue().increment(key);

        if (attempts != null) {
            if (attempts == 1) {
                // 첫 번째 실패 시도, 만료 시간 설정
                redisTemplate.expire(key, securityProperties.getAccountLockDuration(), TimeUnit.MILLISECONDS);
            }

            if (attempts >= securityProperties.getMaxLoginAttempts()) {
                lockAccount(email);
            }
        }
    }

    public void resetFailedAttempts(String email) {
        String key = FAILED_ATTEMPTS_PREFIX + email;
        redisTemplate.delete(key);
    }

    public int getFailedAttempts(String email) {
        String key = FAILED_ATTEMPTS_PREFIX + email;
        String attempts = redisTemplate.opsForValue().get(key);
        return attempts != null ? Integer.parseInt(attempts) : 0;
    }

    public int getRemainingAttempts(String email) {
        int failedAttempts = getFailedAttempts(email);
        return Math.max(0, securityProperties.getMaxLoginAttempts() - failedAttempts);
    }
}