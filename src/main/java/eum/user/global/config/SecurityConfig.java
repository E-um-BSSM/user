package eum.user.global.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import eum.user.domain.auth.application.usecase.AccountLockService;
import eum.user.domain.auth.application.usecase.RateLimitService;
import eum.user.global.security.LoginSecurityFilter;
import eum.user.global.security.UserAuthenticationFilter;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableWebSecurity
@RequiredArgsConstructor
public class SecurityConfig {

    private final UserAuthenticationFilter userAuthenticationFilter;
    private final AccountLockService accountLockService;
    private final RateLimitService rateLimitService;
    private final ObjectMapper objectMapper;

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .csrf(csrf -> csrf.disable())
                .sessionManagement(sm -> sm.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/", "/auth/**").permitAll()
                        .anyRequest().authenticated())
                // 필터 체인 순서:
                // 1. LoginSecurityFilter  → 로그인 요청의 rate limit / account lock 체크
                // 2. UserAuthenticationFilter → JWT 검증 및 SecurityContext 세팅
                .addFilterBefore(
                        new LoginSecurityFilter(accountLockService, rateLimitService, objectMapper),
                        UserAuthenticationFilter.class)
                .addFilterBefore(
                        userAuthenticationFilter,
                        UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }
}
