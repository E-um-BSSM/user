package eum.user.global.util;

import eum.user.global.exception.UnauthorizedException;
import eum.user.global.security.UserAuthenticationDetails;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

@Service
public class SecurityUtil {

    /**
     * SecurityContextHolder에서 현재 인증된 사용자의 userId를 반환한다.
     */
    public static String getCurrentUserId() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated() || auth instanceof AnonymousAuthenticationToken) {
            throw new UnauthorizedException("Authentication required");
        }
        return auth.getName();
    }

    /**
     * SecurityContextHolder에서 현재 요청에 사용된 accessToken을 반환한다.
     */
    public static String getCurrentAccessToken() {
        return getAuthDetails().accessToken();
    }

    /**
     * SecurityContextHolder에서 Redis에 저장된 refreshToken을 반환한다.
     * 토큰이 없거나 만료된 경우 null을 반환할 수 있다.
     */
    public static String getCurrentRefreshToken() {
        return getAuthDetails().refreshToken();
    }

    private static UserAuthenticationDetails getAuthDetails() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated()) {
            throw new UnauthorizedException("Authentication required");
        }

        Object details = auth.getDetails();
        if (!(details instanceof UserAuthenticationDetails authDetails)) {
            throw new UnauthorizedException("Authentication details not available");
        }

        return authDetails;
    }
}
