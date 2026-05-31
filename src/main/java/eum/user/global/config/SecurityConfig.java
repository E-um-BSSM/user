package eum.user.global.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import eum.user.global.security.AccountLockService;
import eum.user.global.security.RateLimitService;
import eum.user.global.security.LoginSecurityFilter;
import eum.user.global.security.UserAuthenticationFilter;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.List;

@Configuration
@EnableWebSecurity
@RequiredArgsConstructor
public class SecurityConfig {

        private final UserAuthenticationFilter userAuthenticationFilter;
        private final AccountLockService accountLockService;
        private final RateLimitService rateLimitService;
        private final ObjectMapper objectMapper;
        private final eum.user.domain.auth.application.usecase.CustomOAuth2UserService customOAuth2UserService;
        private final eum.user.domain.auth.application.usecase.CustomOAuth2SuccessHandler customOAuth2SuccessHandler;
        private final eum.user.domain.auth.application.usecase.CustomOAuth2FailureHandler customOAuth2FailureHandler;

        @Bean
        public PasswordEncoder passwordEncoder() {
                return new BCryptPasswordEncoder();
        }

        @Bean
        public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
                http
                                .cors(cors -> cors.configurationSource(corsConfigurationSource()))
                                .csrf(csrf -> csrf.disable())
                                .httpBasic(AbstractHttpConfigurer::disable)
                                .formLogin(AbstractHttpConfigurer::disable)
                                .logout(AbstractHttpConfigurer::disable)
                                .sessionManagement(sm -> sm.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                                .authorizeHttpRequests(auth -> auth
                                                .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()
                                                .requestMatchers(HttpMethod.POST, "/auth/signin", "/auth/signup",
                                                                "/auth/refresh",
                                                                "/auth/withdraw")
                                                .permitAll()
                                                .requestMatchers(HttpMethod.GET, "/", "/auth/**").permitAll()
                                                .requestMatchers("/auth/**", "/error").permitAll()
                                                .anyRequest().authenticated())
                                .oauth2Login(oauth2 -> oauth2
                                                .authorizationEndpoint(
                                                                auth -> auth.baseUri("/auth/oauth2/authorization"))
                                                .redirectionEndpoint(red -> red.baseUri("/auth/oauth2/callback/*"))
                                                .userInfoEndpoint(userInfo -> userInfo
                                                                .userService(customOAuth2UserService))
                                                .successHandler(customOAuth2SuccessHandler)
                                                .failureHandler(customOAuth2FailureHandler))
                                // 필터 체인 순서:
                                // 1. LoginSecurityFilter → 로그인 요청의 rate limit / account lock 체크
                                // 2. UserAuthenticationFilter → JWT 검증 및 SecurityContext 세팅
                                .addFilterBefore(
                                                userAuthenticationFilter,
                                                UsernamePasswordAuthenticationFilter.class)
                                .addFilterBefore(
                                                new LoginSecurityFilter(accountLockService, rateLimitService,
                                                                objectMapper),
                                                UserAuthenticationFilter.class);

                return http.build();
        }

        @Bean
        public CorsConfigurationSource corsConfigurationSource() {
                CorsConfiguration configuration = new CorsConfiguration();
                configuration.setAllowedOriginPatterns(List.of(
                                "http://localhost:5173",
                                "http://127.0.0.1:5173"));
                configuration.setAllowedMethods(List.of("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"));
                configuration.setAllowedHeaders(List.of("*"));
                configuration.setExposedHeaders(List.of("Authorization"));
                configuration.setAllowCredentials(true);

                UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
                source.registerCorsConfiguration("/**", configuration);
                return source;
        }
}
