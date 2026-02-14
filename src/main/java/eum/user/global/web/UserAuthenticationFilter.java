package eum.user.global.web;

import eum.user.domain.past.repository.TokenRepository;
import eum.user.global.util.JwtUtil;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;

@RequiredArgsConstructor
public class UserAuthenticationFilter extends OncePerRequestFilter {

    private static final String HEADER_ACCESS_TOKEN = "access_token";
    private static final String HEADER_AUTHORIZATION = "Authorization";

    private final JwtUtil jwtUtil;
    private final TokenRepository tokenRepository;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
        String token = resolveToken(request);

        if (token != null && SecurityContextHolder.getContext().getAuthentication() == null) {
            try {
                // JWT 토큰 검증 및 파싱 (한 번만 수행)
                io.jsonwebtoken.Claims claims = jwtUtil.parseClaims(token);

                // 블랙리스트 확인
                if (!tokenRepository.isBlacklisted(token) && "access".equals(claims.get("type", String.class))) {
                    String userId = claims.getSubject();

                    if (userId != null && !userId.isBlank()) {
                        Authentication auth = new UsernamePasswordAuthenticationToken(
                                userId,
                                null,
                                List.of(new SimpleGrantedAuthority("ROLE_USER")));
                        ((UsernamePasswordAuthenticationToken) auth).setDetails(
                                new WebAuthenticationDetailsSource().buildDetails(request));
                        SecurityContextHolder.getContext().setAuthentication(auth);
                    }
                }
            } catch (Exception e) {
                // 유효하지 않은 토큰 혹은 만료된 토큰
            }
        }

        filterChain.doFilter(request, response);
    }

    private String resolveToken(HttpServletRequest request) {
        String token = request.getHeader(HEADER_ACCESS_TOKEN);
        if (token != null && !token.isBlank()) {
            return parseBearer(token);
        }
        String auth = request.getHeader(HEADER_AUTHORIZATION);
        if (auth != null && auth.startsWith("Bearer ")) {
            return parseBearer(auth.substring(7));
        }
        return null;
    }

    private String parseBearer(String raw) {
        return raw.replace("Bearer ", "").trim();
    }
}
