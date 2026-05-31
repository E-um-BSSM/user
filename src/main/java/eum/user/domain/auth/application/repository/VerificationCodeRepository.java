package eum.user.domain.auth.application.repository;

import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Repository;

import java.util.concurrent.TimeUnit;

@Repository
@RequiredArgsConstructor
public class VerificationCodeRepository {

    private final RedisTemplate<String, String> redisTemplate;

    private static final String CODE_PREFIX = "email_code:";
    private static final String VERIFIED_PREFIX = "email_verified:";
    private static final long CODE_TTL_MINUTES = 5;
    private static final long VERIFIED_TTL_MINUTES = 10;

    /**
     * 인증 코드를 Redis에 저장 (5분 TTL)
     */
    public void saveCode(String email, String code) {
        redisTemplate.opsForValue().set(
                CODE_PREFIX + email,
                code,
                CODE_TTL_MINUTES,
                TimeUnit.MINUTES);
    }

    /**
     * 저장된 인증 코드 조회
     */
    public String getCode(String email) {
        return redisTemplate.opsForValue().get(CODE_PREFIX + email);
    }

    /**
     * 인증 코드 삭제 (인증 성공 후)
     */
    public void deleteCode(String email) {
        redisTemplate.delete(CODE_PREFIX + email);
    }

    /**
     * 이메일 인증 완료 상태 저장 (10분 TTL)
     */
    public void markVerified(String email) {
        redisTemplate.opsForValue().set(
                VERIFIED_PREFIX + email,
                "verified",
                VERIFIED_TTL_MINUTES,
                TimeUnit.MINUTES);
    }

    /**
     * 이메일 인증 완료 여부 확인
     */
    public boolean isVerified(String email) {
        return Boolean.TRUE.equals(redisTemplate.hasKey(VERIFIED_PREFIX + email));
    }

    /**
     * 인증 완료 상태 삭제 (회원가입 완료 후)
     */
    public void deleteVerified(String email) {
        redisTemplate.delete(VERIFIED_PREFIX + email);
    }
}
