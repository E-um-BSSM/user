package eum.user.global.security;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import eum.user.domain.auth.application.usecase.AccountLockService;
import eum.user.domain.auth.application.usecase.RateLimitService;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Map;

/**
 * 로그인 요청(/auth/signin POST)에만 동작하는 보안 필터.
 *
 * <p>처리 순서:
 * <ol>
 *   <li>요청 body를 {@link CachedBodyRequestWrapper}로 캐싱하여 컨트롤러까지 body가 유지되도록 한다.</li>
 *   <li>body에서 email을 추출한다.</li>
 *   <li>rate limit 초과 여부를 확인한다.</li>
 *   <li>account lock 여부를 확인한다.</li>
 *   <li>통과 시 rate limit 카운터를 증가시키고 다음 필터로 넘긴다.</li>
 * </ol>
 *
 * <p>기존 {@link eum.user.domain.auth.application.usecase.SignInUseCase}에서
 * rate limit / account lock 체크 및 카운터 증가 로직이 이 필터로 이동됩니다.
 * UseCase에는 실패 시 {@code recordFailedAttempt}, 성공 시 {@code reset} 만 남습니다.
 */
@RequiredArgsConstructor
public class LoginSecurityFilter extends OncePerRequestFilter {

    private static final String LOGIN_PATH = "/auth/signin";
    private static final String LOGIN_METHOD = "POST";

    private final AccountLockService accountLockService;
    private final RateLimitService rateLimitService;
    private final ObjectMapper objectMapper;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {

        if (!isLoginRequest(request)) {
            filterChain.doFilter(request, response);
            return;
        }

        // body를 캐싱하여 이후 컨트롤러에서도 읽을 수 있도록 래핑
        CachedBodyRequestWrapper wrappedRequest = new CachedBodyRequestWrapper(request);

        String email = extractEmail(wrappedRequest.getCachedBody());
        if (email == null || email.isBlank()) {
            sendErrorResponse(response, "Email is required");
            return;
        }

        if (rateLimitService.isRateLimited(email)) {
            sendErrorResponse(response, "Too many login attempts. Please try again later.");
            return;
        }

        if (accountLockService.isAccountLocked(email)) {
            sendErrorResponse(response, "Account is locked due to too many failed attempts. Please try again later.");
            return;
        }

        rateLimitService.incrementLoginAttempt(email);

        filterChain.doFilter(wrappedRequest, response);
    }

    private boolean isLoginRequest(HttpServletRequest request) {
        return LOGIN_METHOD.equalsIgnoreCase(request.getMethod())
                && LOGIN_PATH.equals(request.getServletPath());
    }

    private String extractEmail(byte[] body) {
        try {
            JsonNode node = objectMapper.readTree(body);
            JsonNode emailNode = node.get("email");
            return (emailNode != null && !emailNode.isNull()) ? emailNode.asText() : null;
        } catch (Exception e) {
            return null;
        }
    }

    private void sendErrorResponse(HttpServletResponse response, String message) throws IOException {
        response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.setCharacterEncoding(StandardCharsets.UTF_8.name());
        String json = objectMapper.writeValueAsString(Map.of("message", message));
        response.getWriter().write(json);
    }
}