package eum.user.global.security;

import eum.user.domain.auth.application.repository.TokenRepository;
import eum.user.global.exception.TokenNotFoundException;
import eum.user.global.util.JwtUtil;
import io.jsonwebtoken.JwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Collections;

@Component
@RequiredArgsConstructor
public class UserAuthenticationFilter extends OncePerRequestFilter {

    private static final String HEADER_AUTHORIZATION =  "Authorization";

    private final JwtUtil jwtUtil;
    private final TokenRepository tokenRepository;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {
        String token = resolveToken(request);

        if (token != null) {
            try {
                if (!tokenRepository.isBlacklisted(token) && jwtUtil.validateToken(token) && SecurityContextHolder.getContext().getAuthentication() == null) {
                    String userId = jwtUtil.getUserIdFromToken(token);
                    Authentication auth = new UsernamePasswordAuthenticationToken(userId, null, Collections.emptyList());
                    ((UsernamePasswordAuthenticationToken) auth).setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                    SecurityContextHolder.getContext().setAuthentication(auth);
                }
            }catch (JwtException | IllegalArgumentException e) {
                SecurityContextHolder.clearContext();
            }
        }else {
            throw new TokenNotFoundException("Token not found");
        }
        filterChain.doFilter(request, response);
    }

    private String resolveToken(HttpServletRequest request) {
        String auth = request.getHeader(HEADER_AUTHORIZATION);

        if (auth != null && auth.startsWith("Bearer ")) {
            return parseBearer(auth.substring(7));
        }
        return null;
    }

    private String parseBearer(String raw) {return raw.replace("Bearer ", "").trim();}
}
