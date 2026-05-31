package eum.user.global.security;

/**
 * SecurityContextHolder에 저장되는 인증 세부정보.
 * UserAuthenticationFilter에서 JWT 검증 후 채워지며,
 * SecurityUtil을 통해 컨트롤러에서 꺼낼 수 있다.
 *
 * @param userId       JWT subject (사용자 식별자)
 * @param accessToken  현재 요청에 사용된 액세스 토큰
 * @param refreshToken Redis에 저장된 리프레시 토큰 (없으면 null)
 */
public record UserAuthenticationDetails(
        String userId,
        String accessToken,
        String refreshToken
) {}
