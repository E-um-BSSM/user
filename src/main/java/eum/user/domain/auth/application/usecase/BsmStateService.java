package eum.user.domain.auth.application.usecase;

import eum.user.global.exception.BadRequestException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.util.UUID;
import java.util.concurrent.TimeUnit;

@Service
@RequiredArgsConstructor
public class BsmStateService {

    private static final String BSM_STATE_PREFIX = "bsm_oauth_state:";
    private static final long STATE_TTL_MINUTES = 5L;

    private final RedisTemplate<String, String> redisTemplate;

    public String issueState() {
        String state = UUID.randomUUID().toString();
        redisTemplate.opsForValue().set(BSM_STATE_PREFIX + state, "valid", STATE_TTL_MINUTES, TimeUnit.MINUTES);
        return state;
    }

    public void validateAndConsume(String state) {
        if (state == null || state.isBlank()) {
            throw new BadRequestException("BSM OAuth state is required");
        }

        Boolean deleted = redisTemplate.delete(BSM_STATE_PREFIX + state);
        if (!Boolean.TRUE.equals(deleted)) {
            throw new BadRequestException("BSM OAuth state is invalid or expired");
        }
    }

    public void validateCookieState(String queryState, String cookieState) {
        if (cookieState == null || cookieState.isBlank()) {
            throw new BadRequestException("BSM OAuth state cookie is missing");
        }
        if (!queryState.equals(cookieState)) {
            throw new BadRequestException("BSM OAuth invalid state");
        }
    }
}
